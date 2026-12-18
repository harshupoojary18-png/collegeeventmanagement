package com.example.collegeeventmanagement.data.entity

import androidx.room.Embedded

/**
 * Projection combining an event with its current number of registered students.
 */
data class EventWithCount(
    @Embedded
    val event: EventEntity,
    val registeredCount: Int
)

/**
 * Joined projection showing a student's registration record alongside event & student metadata.
 */
data class RegistrationDetail(
    val registrationId: Long,
    val ticketCode: String,
    val registeredAt: Long,
    val studentId: Long,
    val studentName: String,
    val studentRollNumber: String,
    val studentDepartment: String,
    val studentYear: String,
    val studentEmail: String,
    val studentPhone: String,
    val eventId: Long,
    val eventTitle: String,
    val eventCategory: String,
    val eventDate: String,
    val eventTime: String,
    val eventVenue: String,
    val eventOrganizer: String
)

/**
 * Summary projection for displaying student accounts with total registered events count.
 */
data class StudentRegistrationSummary(
    @Embedded
    val student: StudentEntity,
    val totalRegistrations: Int
)
