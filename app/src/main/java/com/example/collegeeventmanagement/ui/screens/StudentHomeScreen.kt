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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.collegeeventmanagement.data.entity.StudentEntity
import com.example.collegeeventmanagement.ui.components.CategoryBadge
import com.example.collegeeventmanagement.ui.components.CategoryFilterRow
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

private enum class StudentTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Explore", Icons.Rounded.Explore),
    MY_EVENTS("My Events", Icons.Rounded.ConfirmationNumber),
    PROFILE("Profile", Icons.Rounded.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    student: StudentEntity?,
    events: List<EventWithCount>,
    registeredEventIds: Set<Long>,
    myRegistrations: List<RegistrationDetail>,
    snackbarHostState: SnackbarHostState,
    onEventClick: (Long) -> Unit,
    onQuickRegister: (Long) -> Unit,
    onCancelRegistration: (Long) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(StudentTab.DASHBOARD) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<EventCategory?>(null) }

    val filteredEvents = events.filter { item ->
        val matchesCategory = selectedCategory == null ||
            EventCategory.fromValue(item.event.category) == selectedCategory
        val query = searchQuery.trim()
        val matchesQuery = query.isEmpty() ||
            item.event.title.contains(query, ignoreCase = true) ||
            item.event.venue.contains(query, ignoreCase = true) ||
            item.event.organizer.contains(query, ignoreCase = true) ||
            item.event.category.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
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
                                StudentTab.DASHBOARD -> "Student Dashboard"
                                StudentTab.MY_EVENTS -> "My Registered Events"
                                StudentTab.PROFILE -> "My Profile"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        if (student != null) {
                            Text(
                                text = "${student.rollNumber} • ${student.department}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
        bottomBar = {
            NavigationBar {
                StudentTab.entries.forEach { tab ->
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
            StudentTab.DASHBOARD -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        // Welcome Banner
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
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Welcome, ${student?.fullName?.substringBefore(" ") ?: "Student"}!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Explore upcoming campus fests, hackathons, sports tournaments & hands-on workshops.",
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
                                title = "Upcoming Events",
                                value = events.size.toString(),
                                icon = Icons.Rounded.EventAvailable,
                                accentColor = IndigoPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatHighlightCard(
                                title = "My Registered",
                                value = myRegistrations.size.toString(),
                                icon = Icons.Rounded.ConfirmationNumber,
                                accentColor = TealTertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        EventSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it }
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
                                title = "No matching events found",
                                subtitle = "Try clearing your search or switching event categories."
                            )
                        }
                    } else {
                        items(filteredEvents, key = { it.event.id }) { eventWithCount ->
                            val isRegistered = registeredEventIds.contains(eventWithCount.event.id)
                            val isFull =
                                eventWithCount.registeredCount >= eventWithCount.event.maxCapacity
                            EventSummaryCard(
                                eventWithCount = eventWithCount,
                                isRegistered = isRegistered,
                                onClick = { onEventClick(eventWithCount.event.id) },
                                trailingActions = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onEventClick(eventWithCount.event.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Visibility,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.size(6.dp))
                                            Text("Details")
                                        }
                                        if (isRegistered) {
                                            FilledTonalButton(
                                                onClick = { selectedTab = StudentTab.MY_EVENTS },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("View Ticket")
                                            }
                                        } else {
                                            Button(
                                                onClick = {
                                                    onQuickRegister(eventWithCount.event.id)
                                                },
                                                enabled = !isFull,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(if (isFull) "Full" else "Register")
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            StudentTab.MY_EVENTS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Registered Events",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Show your ticket code at the event venue",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = "${myRegistrations.size}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (myRegistrations.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No event registrations yet",
                                subtitle = "Browse upcoming college events on the Explore tab and tap Register to reserve your seat."
                            )
                        }
                    } else {
                        items(myRegistrations, key = { it.registrationId }) { reg ->
                            StudentTicketCard(
                                registration = reg,
                                onViewDetails = { onEventClick(reg.eventId) },
                                onCancelRegistration = { onCancelRegistration(reg.eventId) }
                            )
                        }
                    }
                }
            }

            StudentTab.PROFILE -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (student != null) {
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(IndigoPrimary, CoralSecondary)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.fullName
                                                .split(" ")
                                                .take(2)
                                                .mapNotNull { it.firstOrNull()?.uppercase() }
                                                .joinToString(""),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = student.fullName,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = "${student.department} • ${student.year}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                HorizontalDivider()

                                ProfileDetailRow(Icons.Rounded.Badge, "Roll Number", student.rollNumber)
                                ProfileDetailRow(Icons.Rounded.School, "Department", student.department)
                                ProfileDetailRow(Icons.Rounded.Email, "Email", student.email)
                                ProfileDetailRow(Icons.Rounded.Phone, "Phone", student.phone)
                                ProfileDetailRow(
                                    Icons.Rounded.ConfirmationNumber,
                                    "Registered Events",
                                    "${myRegistrations.size} active registrations"
                                )
                            }
                        }

                        Button(
                            onClick = onLogout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Sign Out", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentTicketCard(
    registration: RegistrationDetail,
    onViewDetails: () -> Unit,
    onCancelRegistration: () -> Unit
) {
    val formattedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        .format(Date(registration.registeredAt))

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = registration.eventCategory)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = registration.ticketCode,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = registration.eventTitle,
                style = MaterialTheme.typography.titleLarge
            )

            InfoMiniItem(
                icon = Icons.Rounded.CalendarMonth,
                text = "${registration.eventDate} at ${registration.eventTime}",
                tint = MaterialTheme.colorScheme.primary
            )
            InfoMiniItem(
                icon = Icons.Rounded.LocationOn,
                text = "${registration.eventVenue} • ${registration.eventOrganizer}",
                tint = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = "Registered on: $formattedDate",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Event Details")
                }
                OutlinedButton(
                    onClick = onCancelRegistration,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
