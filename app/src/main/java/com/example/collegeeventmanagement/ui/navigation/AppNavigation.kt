package com.example.collegeeventmanagement.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.collegeeventmanagement.data.entity.EventEntity
import com.example.collegeeventmanagement.ui.screens.AdminEventFormScreen
import com.example.collegeeventmanagement.ui.screens.AdminEventParticipantsScreen
import com.example.collegeeventmanagement.ui.screens.AdminHomeScreen
import com.example.collegeeventmanagement.ui.screens.AuthScreen
import com.example.collegeeventmanagement.ui.screens.EventDetailScreen
import com.example.collegeeventmanagement.ui.screens.StudentHomeScreen
import com.example.collegeeventmanagement.ui.viewmodel.CollegeEventViewModel
import com.example.collegeeventmanagement.ui.viewmodel.UserSession

private object Routes {
    const val AUTH = "auth"
    const val STUDENT_HOME = "student_home"
    const val ADMIN_HOME = "admin_home"
    const val EVENT_DETAIL = "event_detail/{eventId}"
    const val ADMIN_EVENT_FORM = "admin_event_form?eventId={eventId}"
    const val ADMIN_EVENT_PARTICIPANTS = "admin_event_participants/{eventId}"

    fun eventDetail(eventId: Long) = "event_detail/$eventId"
    fun adminEventForm(eventId: Long? = null) =
        if (eventId != null) "admin_event_form?eventId=$eventId" else "admin_event_form"
    fun adminEventParticipants(eventId: Long) = "admin_event_participants/$eventId"
}

@Composable
fun CollegeEventApp(
    modifier: Modifier = Modifier,
    viewModel: CollegeEventViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val session by viewModel.session.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val currentStudent by viewModel.currentStudent.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val registeredEventIds by viewModel.registeredEventIds.collectAsStateWithLifecycle()
    val myRegistrations by viewModel.myRegistrations.collectAsStateWithLifecycle()
    val allRegistrations by viewModel.allRegistrations.collectAsStateWithLifecycle()
    val allStudentSummaries by viewModel.allStudentSummaries.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.AUTH,
        modifier = modifier
    ) {
        composable(Routes.AUTH) {
            AuthScreen(
                authError = authError,
                onClearError = viewModel::clearAuthError,
                onStudentLogin = { identifier, password ->
                    viewModel.loginStudent(identifier, password) {
                        navController.navigate(Routes.STUDENT_HOME) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    }
                },
                onStudentRegister = { fullName, roll, dept, year, email, phone, password ->
                    viewModel.registerStudent(
                        fullName = fullName,
                        rollNumber = roll,
                        department = dept,
                        year = year,
                        email = email,
                        phone = phone,
                        password = password
                    ) {
                        navController.navigate(Routes.STUDENT_HOME) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    }
                },
                onAdminLogin = { usernameOrEmail, password ->
                    viewModel.loginAdmin(usernameOrEmail, password) {
                        navController.navigate(Routes.ADMIN_HOME) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.STUDENT_HOME) {
            StudentHomeScreen(
                student = currentStudent,
                events = events,
                registeredEventIds = registeredEventIds,
                myRegistrations = myRegistrations,
                snackbarHostState = snackbarHostState,
                onEventClick = { eventId ->
                    navController.navigate(Routes.eventDetail(eventId))
                },
                onQuickRegister = viewModel::registerForEvent,
                onCancelRegistration = viewModel::cancelRegistration,
                onLogout = {
                    viewModel.logout {
                        navController.navigate(Routes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Routes.ADMIN_HOME) {
            AdminHomeScreen(
                events = events,
                allRegistrations = allRegistrations,
                studentSummaries = allStudentSummaries,
                snackbarHostState = snackbarHostState,
                onAddEvent = {
                    navController.navigate(Routes.adminEventForm())
                },
                onEditEvent = { eventId ->
                    navController.navigate(Routes.adminEventForm(eventId))
                },
                onDeleteEvent = viewModel::deleteEvent,
                onEventClick = { eventId ->
                    navController.navigate(Routes.eventDetail(eventId))
                },
                onViewParticipants = { eventId ->
                    navController.navigate(Routes.adminEventParticipants(eventId))
                },
                onLogout = {
                    viewModel.logout {
                        navController.navigate(Routes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.EVENT_DETAIL,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getLong("eventId") ?: -1L
            val eventWithCount by viewModel.observeEventWithCount(eventId)
                .collectAsStateWithLifecycle(initialValue = null)
            val isRegistered = registeredEventIds.contains(eventId)
            val registration = myRegistrations.firstOrNull { it.eventId == eventId }

            EventDetailScreen(
                eventWithCount = eventWithCount,
                isAdmin = session is UserSession.Admin,
                isRegistered = isRegistered,
                myRegistration = registration,
                snackbarHostState = snackbarHostState,
                onBack = { navController.popBackStack() },
                onRegister = viewModel::registerForEvent,
                onCancelRegistration = viewModel::cancelRegistration,
                onEditEvent = { id ->
                    navController.navigate(Routes.adminEventForm(id))
                },
                onViewParticipants = { id ->
                    navController.navigate(Routes.adminEventParticipants(id))
                }
            )
        }

        composable(
            route = Routes.ADMIN_EVENT_FORM,
            arguments = listOf(
                navArgument("eventId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val argId = backStackEntry.arguments?.getLong("eventId") ?: -1L
            val existingEvent by produceState<EventEntity?>(initialValue = null, key1 = argId) {
                value = if (argId > 0L) viewModel.getEventById(argId) else null
            }

            if (argId <= 0L || existingEvent != null) {
                AdminEventFormScreen(
                    existingEvent = existingEvent,
                    onBack = { navController.popBackStack() },
                    onSave = { id, title, desc, cat, date, time, venue, org, cap, onError ->
                        viewModel.saveEvent(
                            existingEventId = id,
                            title = title,
                            description = desc,
                            category = cat,
                            date = date,
                            time = time,
                            venue = venue,
                            organizer = org,
                            maxCapacityText = cap,
                            onValidationError = onError,
                            onSuccess = { navController.popBackStack() }
                        )
                    }
                )
            }
        }

        composable(
            route = Routes.ADMIN_EVENT_PARTICIPANTS,
            arguments = listOf(navArgument("eventId") { type = NavType.LongType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getLong("eventId") ?: -1L
            val eventWithCount by viewModel.observeEventWithCount(eventId)
                .collectAsStateWithLifecycle(initialValue = null)
            val participants by viewModel.observeEventParticipants(eventId)
                .collectAsStateWithLifecycle(initialValue = emptyList())

            AdminEventParticipantsScreen(
                eventWithCount = eventWithCount,
                participants = participants,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
