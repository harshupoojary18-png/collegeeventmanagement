package com.example.collegeeventmanagement.data.repository

import com.example.collegeeventmanagement.data.database.CollegeEventDatabase
import com.example.collegeeventmanagement.data.entity.EventEntity
import com.example.collegeeventmanagement.data.entity.EventWithCount
import com.example.collegeeventmanagement.data.entity.RegistrationDetail
import com.example.collegeeventmanagement.data.entity.RegistrationEntity
import com.example.collegeeventmanagement.data.entity.StudentEntity
import com.example.collegeeventmanagement.data.entity.StudentRegistrationSummary
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

/**
 * Single source of truth coordinating Room DAOs for students, events, and registrations.
 */
class CollegeEventRepository(private val database: CollegeEventDatabase) {

    private val studentDao = database.studentDao()
    private val eventDao = database.eventDao()
    private val registrationDao = database.registrationDao()

    val allEventsWithCounts: Flow<List<EventWithCount>> = eventDao.observeAllEventsWithCounts()
    val allRegistrations: Flow<List<RegistrationDetail>> = registrationDao.observeAllRegistrations()
    val allStudentSummaries: Flow<List<StudentRegistrationSummary>> =
        studentDao.observeAllStudentSummaries()

    suspend fun seedIfEmpty() {
        database.seedSampleDataIfEmpty()
    }

    fun observeStudentById(studentId: Long): Flow<StudentEntity?> =
        studentDao.observeStudentById(studentId)

    fun observeEventWithCount(eventId: Long): Flow<EventWithCount?> =
        eventDao.observeEventWithCountById(eventId)

    fun observeRegisteredEventIds(studentId: Long): Flow<List<Long>> =
        registrationDao.observeRegisteredEventIds(studentId)

    fun observeStudentRegistrations(studentId: Long): Flow<List<RegistrationDetail>> =
        registrationDao.observeStudentRegistrations(studentId)

    fun observeEventRegistrations(eventId: Long): Flow<List<RegistrationDetail>> =
        registrationDao.observeEventRegistrations(eventId)

    suspend fun getEventById(eventId: Long): EventEntity? = eventDao.getEventById(eventId)

    suspend fun registerStudent(
        fullName: String,
        rollNumber: String,
        department: String,
        year: String,
        email: String,
        phone: String,
        password: String
    ): Result<StudentEntity> {
        val cleanEmail = email.trim()
        val cleanRoll = rollNumber.trim().uppercase()

        if (studentDao.getStudentByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        if (studentDao.getStudentByRollNumber(cleanRoll) != null) {
            return Result.failure(IllegalArgumentException("This roll number is already registered."))
        }

        val entity = StudentEntity(
            fullName = fullName.trim(),
            rollNumber = cleanRoll,
            department = department.trim(),
            year = year.trim(),
            email = cleanEmail,
            phone = phone.trim(),
            password = password
        )
        val id = studentDao.insertStudent(entity)
        return Result.success(entity.copy(id = id))
    }

    suspend fun loginStudent(identifier: String, password: String): Result<StudentEntity> {
        val student = studentDao.loginStudent(identifier.trim(), password)
            ?: return Result.failure(IllegalArgumentException("Invalid email/roll number or password."))
        return Result.success(student)
    }

    suspend fun saveEvent(event: EventEntity): Result<Long> {
        return try {
            if (event.id == 0L) {
                val id = eventDao.insertEvent(event)
                Result.success(id)
            } else {
                eventDao.updateEvent(event)
                Result.success(event.id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: Long): Result<Unit> {
        return try {
            eventDao.deleteEventById(eventId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerForEvent(studentId: Long, eventId: Long): Result<String> {
        val event = eventDao.getEventById(eventId)
            ?: return Result.failure(IllegalStateException("Event no longer exists."))

        if (registrationDao.isStudentRegistered(studentId, eventId)) {
            return Result.failure(IllegalStateException("You are already registered for this event."))
        }

        val currentCount = registrationDao.getRegistrationCountForEvent(eventId)
        if (currentCount >= event.maxCapacity) {
            return Result.failure(IllegalStateException("Sorry, all seats for this event are full."))
        }

        val randomSuffix = Random.nextInt(100, 999)
        val ticketCode = "EVT-${eventId}-${studentId}$randomSuffix"
        registrationDao.insertRegistration(
            RegistrationEntity(
                studentId = studentId,
                eventId = eventId,
                ticketCode = ticketCode
            )
        )
        return Result.success(ticketCode)
    }

    suspend fun cancelRegistration(studentId: Long, eventId: Long): Result<Unit> {
        return try {
            registrationDao.deleteRegistration(studentId, eventId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
