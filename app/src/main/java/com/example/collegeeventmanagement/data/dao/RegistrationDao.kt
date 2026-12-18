package com.example.collegeeventmanagement.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.collegeeventmanagement.data.entity.RegistrationDetail
import com.example.collegeeventmanagement.data.entity.RegistrationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistrationDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRegistration(registration: RegistrationEntity): Long

    @Query("DELETE FROM registrations WHERE studentId = :studentId AND eventId = :eventId")
    suspend fun deleteRegistration(studentId: Long, eventId: Long)

    @Query("SELECT eventId FROM registrations WHERE studentId = :studentId")
    fun observeRegisteredEventIds(studentId: Long): Flow<List<Long>>

    @Query(
        """
        SELECT 
            r.id AS registrationId,
            r.ticketCode AS ticketCode,
            r.registeredAt AS registeredAt,
            s.id AS studentId,
            s.fullName AS studentName,
            s.rollNumber AS studentRollNumber,
            s.department AS studentDepartment,
            s.year AS studentYear,
            s.email AS studentEmail,
            s.phone AS studentPhone,
            e.id AS eventId,
            e.title AS eventTitle,
            e.category AS eventCategory,
            e.date AS eventDate,
            e.time AS eventTime,
            e.venue AS eventVenue,
            e.organizer AS eventOrganizer
        FROM registrations r
        INNER JOIN students s ON r.studentId = s.id
        INNER JOIN events e ON r.eventId = e.id
        WHERE r.studentId = :studentId
        ORDER BY r.registeredAt DESC
        """
    )
    fun observeStudentRegistrations(studentId: Long): Flow<List<RegistrationDetail>>

    @Query(
        """
        SELECT 
            r.id AS registrationId,
            r.ticketCode AS ticketCode,
            r.registeredAt AS registeredAt,
            s.id AS studentId,
            s.fullName AS studentName,
            s.rollNumber AS studentRollNumber,
            s.department AS studentDepartment,
            s.year AS studentYear,
            s.email AS studentEmail,
            s.phone AS studentPhone,
            e.id AS eventId,
            e.title AS eventTitle,
            e.category AS eventCategory,
            e.date AS eventDate,
            e.time AS eventTime,
            e.venue AS eventVenue,
            e.organizer AS eventOrganizer
        FROM registrations r
        INNER JOIN students s ON r.studentId = s.id
        INNER JOIN events e ON r.eventId = e.id
        WHERE r.eventId = :eventId
        ORDER BY r.registeredAt DESC
        """
    )
    fun observeEventRegistrations(eventId: Long): Flow<List<RegistrationDetail>>

    @Query(
        """
        SELECT 
            r.id AS registrationId,
            r.ticketCode AS ticketCode,
            r.registeredAt AS registeredAt,
            s.id AS studentId,
            s.fullName AS studentName,
            s.rollNumber AS studentRollNumber,
            s.department AS studentDepartment,
            s.year AS studentYear,
            s.email AS studentEmail,
            s.phone AS studentPhone,
            e.id AS eventId,
            e.title AS eventTitle,
            e.category AS eventCategory,
            e.date AS eventDate,
            e.time AS eventTime,
            e.venue AS eventVenue,
            e.organizer AS eventOrganizer
        FROM registrations r
        INNER JOIN students s ON r.studentId = s.id
        INNER JOIN events e ON r.eventId = e.id
        ORDER BY r.registeredAt DESC
        """
    )
    fun observeAllRegistrations(): Flow<List<RegistrationDetail>>

    @Query("SELECT EXISTS(SELECT 1 FROM registrations WHERE studentId = :studentId AND eventId = :eventId)")
    suspend fun isStudentRegistered(studentId: Long, eventId: Long): Boolean

    @Query("SELECT COUNT(*) FROM registrations WHERE eventId = :eventId")
    suspend fun getRegistrationCountForEvent(eventId: Long): Int
}
