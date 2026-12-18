package com.example.collegeeventmanagement.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.collegeeventmanagement.data.entity.EventCategory
import com.example.collegeeventmanagement.data.entity.EventWithCount
import com.example.collegeeventmanagement.data.entity.RegistrationDetail
import com.example.collegeeventmanagement.data.entity.StudentRegistrationSummary
import com.example.collegeeventmanagement.ui.components.CategoryBadge
import com.example.collegeeventmanagement.ui.components.CategoryFilterRow
import com.example.collegeeventmanagement.ui.components.ConfirmDeleteEventDialog
import com.example.collegeeventmanagement.ui.components.EmptyStateCard
import com.example.collegeeventmanagement.ui.components.EventSearchBar
import com.example.collegeeventmanagement.ui.components.EventSummaryCard
import com.example.collegeeventmanagement.ui.components.InfoMiniItem
import com.example.collegeeventmanagement.ui.components.StatHighlightCard
import com.example.collegeeventmanagement.ui.theme.CoralSecondary
import com.example.collegeeventmanagement.ui.theme.IndigoPrimary
import com.example.collegeeventmanagement.ui.theme.IndigoPrimaryDark
import com.example.collegeeventmanagement.ui.theme.TealTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AdminTab(val label: String, val icon: ImageVector) {
    EVENTS("Events", Icons.AutoMirrored.Rounded.EventNote),
    REGISTRATIONS("Registrations", Icons.Rounded.AssignmentInd),
    STUDENTS("Students", Icons.Rounded.Groups)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    events: List<EventWithCount>,
    allRegistrations: List<RegistrationDetail>,
    studentSummaries: List<StudentRegistrationSummary>,
    snackbarHostState: SnackbarHostState,
    onAddEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
    onDeleteEvent: (eventId: Long, title: String) -> Unit,
    onEventClick: (Long) -> Unit,
    onViewParticipants: (Long) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(AdminTab.EVENTS) }
    var eventSearch by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<EventCategory?>(null) }
    var registrationSearch by rememberSaveable { mutableStateOf("") }
    var studentSearch by rememberSaveable { mutableStateOf("") }
    var eventPendingDelete by remember { mutableStateOf<EventWithCount?>(null) }

    val filteredEvents = events.filter { item ->
        val matchesCategory = selectedCategory == null ||
            EventCategory.fromValue(item.event.category) == selectedCategory
        val q = eventSearch.trim()
        val matchesQuery = q.isEmpty() ||
            item.event.title.contains(q, ignoreCase = true) ||
            item.event.venue.contains(q, ignoreCase = true) ||
            item.event.organizer.contains(q, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    val filteredRegistrations = allRegistrations.filter { reg ->
        val q = registrationSearch.trim()
        q.isEmpty() ||
            reg.studentName.contains(q, ignoreCase = true) ||
            reg.studentRollNumber.contains(q, ignoreCase = true) ||
            reg.eventTitle.contains(q, ignoreCase = true) ||
            reg.ticketCode.contains(q, ignoreCase = true)
    }

    val filteredStudents = studentSummaries.filter { summary ->
        val q = studentSearch.trim()
        q.isEmpty() ||
            summary.student.fullName.contains(q, ignoreCase = true) ||
            summary.student.rollNumber.contains(q, ignoreCase = true) ||
            summary.student.department.contains(q, ignoreCase = true) ||
            summary.student.email.contains(q, ignoreCase = true)
    }

    eventPendingDelete?.let { pending ->
        ConfirmDeleteEventDialog(
            eventTitle = pending.event.title,
            onConfirm = {
                onDeleteEvent(pending.event.id, pending.event.title)
                eventPendingDelete = null
            },
            onDismiss = { eventPendingDelete = null }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (selectedTab) {
                                AdminTab.EVENTS -> "Admin Event Manager"
                                AdminTab.REGISTRATIONS -> "Registration Records"
                                AdminTab.STUDENTS -> "Registered Students"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Administrator Portal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Logout"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (selectedTab == AdminTab.EVENTS) {
                ExtendedFloatingActionButton(
                    onClick = onAddEvent,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Add Event", fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        bottomBar = {
            NavigationBar {
                AdminTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            AdminTab.EVENTS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(IndigoPrimaryDark, IndigoPrimary, CoralSecondary)
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Manage College Events",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Create, update, or remove events and track live student registrations.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatHighlightCard(
                                title = "Total Events",
                                value = events.size.toString(),
                                icon = Icons.AutoMirrored.Rounded.EventNote,
                                accentColor = IndigoPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatHighlightCard(
                                title = "Registrations",
                                value = allRegistrations.size.toString(),
                                icon = Icons.Rounded.ConfirmationNumber,
                                accentColor = TealTertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        EventSearchBar(
                            query = eventSearch,
                            onQueryChange = { eventSearch = it }
                        )
                    }

                    item {
                        CategoryFilterRow(
                            selectedCategory = selectedCategory,
                            onCategorySelected = { selectedCategory = it }
                        )
                    }

                    if (filteredEvents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No events found",
                                subtitle = "Tap + Add Event to publish a new college event."
                            )
                        }
                    } else {
                        items(filteredEvents, key = { it.event.id }) { eventWithCount ->
                            EventSummaryCard(
                                eventWithCount = eventWithCount,
                                isRegistered = false,
                                onClick = { onEventClick(eventWithCount.event.id) },
                                trailingActions = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onViewParticipants(eventWithCount.event.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Groups,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.size(6.dp))
                                            Text("Students (${eventWithCount.registeredCount})")
                                        }
                                        OutlinedButton(
                                            onClick = { onEditEvent(eventWithCount.event.id) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit Event",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.size(4.dp))
                                            Text("Edit")
                                        }
                                        IconButton(
                                            onClick = { eventPendingDelete = eventWithCount }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete Event",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            AdminTab.REGISTRATIONS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        EventSearchBar(
                            query = registrationSearch,
                            onQueryChange = { registrationSearch = it },
                            placeholder = "Search by student, roll no, ticket, or event..."
                        )
                    }

                    item {
                        Text(
                            text = "Showing ${filteredRegistrations.size} registration record(s)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (filteredRegistrations.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No registration records",
                                subtitle = "Student event registrations will appear here as soon as students sign up."
                            )
                        }
                    } else {
                        items(filteredRegistrations, key = { it.registrationId }) { detail ->
                            AdminRegistrationDetailCard(detail = detail)
                        }
                    }
                }
            }

            AdminTab.STUDENTS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        EventSearchBar(
                            query = studentSearch,
                            onQueryChange = { studentSearch = it },
                            placeholder = "Search students by name, roll no, department..."
                        )
                    }

                    item {
                        Text(
                            text = "${filteredStudents.size} registered student account(s)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (filteredStudents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No matching students",
                                subtitle = "Students who register on the app will appear in this directory.",
                                icon = Icons.Rounded.Groups
                            )
                        }
                    } else {
                        items(filteredStudents, key = { it.student.id }) { summary ->
                            StudentDirectoryCard(summary = summary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRegistrationDetailCard(
    detail: RegistrationDetail,
    modifier: Modifier = Modifier
) {
    val formattedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        .format(Date(detail.registeredAt))

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = detail.eventCategory)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = detail.ticketCode,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = detail.eventTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = detail.studentName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = detail.studentRollNumber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            InfoMiniItem(
                icon = Icons.Rounded.School,
                text = "${detail.studentDepartment} • ${detail.studentYear}",
                tint = MaterialTheme.colorScheme.primary
            )
            InfoMiniItem(
                icon = Icons.Rounded.Email,
                text = detail.studentEmail,
                tint = MaterialTheme.colorScheme.secondary
            )
            InfoMiniItem(
                icon = Icons.Rounded.Phone,
                text = detail.studentPhone,
                tint = TealTertiary
            )
            InfoMiniItem(
                icon = Icons.Rounded.CalendarMonth,
                text = "Registered: $formattedDate",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudentDirectoryCard(summary: StudentRegistrationSummary) {
    val student = summary.student
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(IndigoPrimary, CoralSecondary))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = student.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            text = student.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${student.department} • ${student.year}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${summary.totalRegistrations} events",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider()

            InfoMiniItem(
                icon = Icons.Rounded.Badge,
                text = "Roll No: ${student.rollNumber}",
                tint = IndigoPrimary
            )
            InfoMiniItem(
                icon = Icons.Rounded.Email,
                text = student.email,
                tint = CoralSecondary
            )
            InfoMiniItem(
                icon = Icons.Rounded.Phone,
                text = student.phone,
                tint = TealTertiary
            )
        }
    }
}
