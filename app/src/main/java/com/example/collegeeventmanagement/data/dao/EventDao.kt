package com.example.collegeeventmanagement.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.collegeeventmanagement.data.entity.EventEntity
import com.example.collegeeventmanagement.data.entity.EventWithCount
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>): List<Long>

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Delete
    suspend fun deleteEvent(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteEventById(eventId: Long)

    @Query(
        """
        SELECT e.*, COUNT(r.id) AS registeredCount
        FROM events e
        LEFT JOIN registrations r ON e.id = r.eventId
        GROUP BY e.id
        ORDER BY e.createdAt DESC
        """
    )
    fun observeAllEventsWithCounts(): Flow<List<EventWithCount>>

    @Query(
        """
        SELECT e.*, COUNT(r.id) AS registeredCount
        FROM events e
        LEFT JOIN registrations r ON e.id = r.eventId
        WHERE e.id = :eventId
        GROUP BY e.id
        LIMIT 1
        """
    )
    fun observeEventWithCountById(eventId: Long): Flow<EventWithCount?>

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    suspend fun getEventById(eventId: Long): EventEntity?

    @Query("SELECT COUNT(*) FROM events")
    suspend fun getEventCount(): Int
}
