package com.example.collegeeventmanagement.ui.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.collegeeventmanagement.data.database.CollegeEventDatabase
import com.example.collegeeventmanagement.data.entity.EventEntity
import com.example.collegeeventmanagement.data.entity.EventWithCount
import com.example.collegeeventmanagement.data.entity.RegistrationDetail
import com.example.collegeeventmanagement.data.entity.StudentEntity
import com.example.collegeeventmanagement.data.entity.StudentRegistrationSummary
import com.example.collegeeventmanagement.data.repository.CollegeEventRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UserSession {
    data object LoggedOut : UserSession
    data class Student(val studentId: Long) : UserSession
    data object Admin : UserSession
}

@OptIn(ExperimentalCoroutinesApi::class)
class CollegeEventViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CollegeEventRepository(CollegeEventDatabase.getInstance(application))

    private val _session = MutableStateFlow<UserSession>(UserSession.LoggedOut)
    val session: StateFlow<UserSession> = _session.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val events: StateFlow<List<EventWithCount>> = repository.allEventsWithCounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allRegistrations: StateFlow<List<RegistrationDetail>> = repository.allRegistrations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allStudentSummaries: StateFlow<List<StudentRegistrationSummary>> =
        repository.allStudentSummaries
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentStudent: StateFlow<StudentEntity?> = _session
        .flatMapLatest { session ->
            when (session) {
                is UserSession.Student -> repository.observeStudentById(session.studentId)
                else -> flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val registeredEventIds: StateFlow<Set<Long>> = _session
        .flatMapLatest { session ->
            when (session) {
                is UserSession.Student -> repository.observeRegisteredEventIds(session.studentId)
                    .map { it.toSet() }
                else -> flowOf(emptySet())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val myRegistrations: StateFlow<List<RegistrationDetail>> = _session
        .flatMapLatest { session ->
            when (session) {
                is UserSession.Student -> repository.observeStudentRegistrations(session.studentId)
                else -> flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun loginStudent(identifier: String, password: String, onSuccess: () -> Unit) {
        if (identifier.isBlank() || password.isBlank()) {
            _authError.value = "Please enter your email/roll number and password."
            return
        }
        viewModelScope.launch {
            repository.seedIfEmpty()
            val result = repository.loginStudent(identifier, password)
            result.onSuccess { student ->
                _authError.value = null
                _session.value = UserSession.Student(student.id)
                _snackbarMessage.tryEmit("Welcome back, ${student.fullName}!")
                onSuccess()
            }.onFailure { error ->
                _authError.value = error.message ?: "Login failed."
            }
        }
    }

    fun registerStudent(
        fullName: String,
        rollNumber: String,
        department: String,
        year: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        when {
            fullName.isBlank() -> {
                _authError.value = "Please enter your full name."
                return
            }
            rollNumber.isBlank() -> {
                _authError.value = "Please enter your college roll number."
                return
            }
            department.isBlank() -> {
                _authError.value = "Please select or enter your department."
                return
            }
            year.isBlank() -> {
                _authError.value = "Please select your academic year."
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                _authError.value = "Please enter a valid email address."
                return
            }
            phone.trim().length < 10 -> {
                _authError.value = "Please enter a valid 10-digit phone number."
                return
            }
            password.length < 6 -> {
                _authError.value = "Password must be at least 6 characters."
                return
            }
        }

        viewModelScope.launch {
            repository.seedIfEmpty()
            val result = repository.registerStudent(
                fullName = fullName,
                rollNumber = rollNumber,
                department = department,
                year = year,
                email = email,
                phone = phone,
                password = password
            )
            result.onSuccess { student ->
                _authError.value = null
                _session.value = UserSession.Student(student.id)
                _snackbarMessage.tryEmit("Registration successful! Welcome, ${student.fullName}.")
                onSuccess()
            }.onFailure { error ->
                _authError.value = error.message ?: "Registration failed."
            }
        }
    }

    fun loginAdmin(usernameOrEmail: String, password: String, onSuccess: () -> Unit) {
        val cleanId = usernameOrEmail.trim()
        if (cleanId.isEmpty() || password.isBlank()) {
            _authError.value = "Please enter Admin ID/email and password."
            return
        }
        val isValidAdmin = (cleanId.equals(ADMIN_EMAIL, ignoreCase = true) ||
            cleanId.equals(ADMIN_USERNAME, ignoreCase = true)) &&
            password == ADMIN_PASSWORD

        if (!isValidAdmin) {
            _authError.value = "Invalid admin credentials. Try admin@college.edu / admin123."
            return
        }

        viewModelScope.launch {
            repository.seedIfEmpty()
            _authError.value = null
            _session.value = UserSession.Admin
            _snackbarMessage.tryEmit("Signed in to Admin Portal.")
            onSuccess()
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        _session.value = UserSession.LoggedOut
        _authError.value = null
        onLoggedOut()
    }

    fun observeEventWithCount(eventId: Long): Flow<EventWithCount?> =
        repository.observeEventWithCount(eventId)

    fun observeEventParticipants(eventId: Long): Flow<List<RegistrationDetail>> =
        repository.observeEventRegistrations(eventId)

    suspend fun getEventById(eventId: Long): EventEntity? = repository.getEventById(eventId)

    fun registerForEvent(eventId: Long) {
        val studentSession = _session.value as? UserSession.Student
        if (studentSession == null) {
            _snackbarMessage.tryEmit("Please log in as a student to register.")
            return
        }
        viewModelScope.launch {
            repository.registerForEvent(studentSession.studentId, eventId)
                .onSuccess { ticketCode ->
                    _snackbarMessage.tryEmit("Registered! Ticket ID: $ticketCode")
                }
                .onFailure { error ->
                    _snackbarMessage.tryEmit(error.message ?: "Could not register for event.")
                }
        }
    }

    fun cancelRegistration(eventId: Long) {
        val studentSession = _session.value as? UserSession.Student ?: return
        viewModelScope.launch {
            repository.cancelRegistration(studentSession.studentId, eventId)
                .onSuccess {
                    _snackbarMessage.tryEmit("Registration cancelled.")
                }
                .onFailure { error ->
                    _snackbarMessage.tryEmit(error.message ?: "Failed to cancel registration.")
                }
        }
    }

    fun saveEvent(
        existingEventId: Long?,
        title: String,
        description: String,
        category: String,
        date: String,
        time: String,
        venue: String,
        organizer: String,
        maxCapacityText: String,
        onValidationError: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        val capacity = maxCapacityText.trim().toIntOrNull()
        when {
            title.isBlank() -> {
                onValidationError("Event title is required.")
                return
            }
            description.isBlank() -> {
                onValidationError("Event description is required.")
                return
            }
            date.isBlank() -> {
                onValidationError("Event date is required.")
                return
            }
            time.isBlank() -> {
                onValidationError("Event time is required.")
                return
            }
            venue.isBlank() -> {
                onValidationError("Event venue is required.")
                return
            }
            organizer.isBlank() -> {
                onValidationError("Organizer name is required.")
                return
            }
            capacity == null || capacity <= 0 -> {
                onValidationError("Max capacity must be a positive number.")
                return
            }
        }

        viewModelScope.launch {
            val existing = existingEventId?.let { repository.getEventById(it) }
            val entity = EventEntity(
                id = existingEventId ?: 0L,
                title = title.trim(),
                description = description.trim(),
                category = category,
                date = date.trim(),
                time = time.trim(),
                venue = venue.trim(),
                organizer = organizer.trim(),
                maxCapacity = capacity,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repository.saveEvent(entity)
                .onSuccess {
                    val action = if (existingEventId == null) "created" else "updated"
                    _snackbarMessage.tryEmit("Event \"$title\" $action successfully!")
                    onSuccess()
                }
                .onFailure { error ->
                    onValidationError(error.message ?: "Unable to save event.")
                }
        }
    }

    fun deleteEvent(eventId: Long, eventTitle: String) {
        viewModelScope.launch {
            repository.deleteEvent(eventId)
                .onSuccess {
                    _snackbarMessage.tryEmit("Deleted \"$eventTitle\".")
                }
                .onFailure { error ->
                    _snackbarMessage.tryEmit(error.message ?: "Failed to delete event.")
                }
        }
    }

    companion object {
        const val ADMIN_EMAIL = "admin@college.edu"
        const val ADMIN_USERNAME = "admin"
        const val ADMIN_PASSWORD = "admin123"
    }
}
