package com.example.collegeeventmanagement.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a registered college student stored in Room Database.
 */
@Entity(
    tableName = "students",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["rollNumber"], unique = true)
    ]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fullName: String,
    val rollNumber: String,
    val department: String,
    val year: String,
    val email: String,
    val phone: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis()
)
