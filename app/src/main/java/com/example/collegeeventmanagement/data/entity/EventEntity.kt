package com.example.collegeeventmanagement.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a college event managed by Admin and browsed by Students.
 */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String,
    val category: String,
    val date: String,
    val time: String,
    val venue: String,
    val organizer: String,
    val maxCapacity: Int,
    val createdAt: Long = System.currentTimeMillis()
)
