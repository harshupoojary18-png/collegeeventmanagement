package com.example.collegeeventmanagement.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.collegeeventmanagement.data.entity.StudentEntity
import com.example.collegeeventmanagement.data.entity.StudentRegistrationSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudent(student: StudentEntity): Long

    @Query("SELECT * FROM students WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getStudentByEmail(email: String): StudentEntity?

    @Query("SELECT * FROM students WHERE LOWER(rollNumber) = LOWER(:rollNumber) LIMIT 1")
    suspend fun getStudentByRollNumber(rollNumber: String): StudentEntity?

    @Query(
        """
        SELECT * FROM students 
        WHERE (LOWER(email) = LOWER(:identifier) OR LOWER(rollNumber) = LOWER(:identifier))
          AND password = :password 
        LIMIT 1
        """
    )
    suspend fun loginStudent(identifier: String, password: String): StudentEntity?

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: Long): StudentEntity?

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    fun observeStudentById(studentId: Long): Flow<StudentEntity?>

    @Query(
        """
        SELECT s.*, COUNT(r.id) AS totalRegistrations
        FROM students s
        LEFT JOIN registrations r ON s.id = r.studentId
        GROUP BY s.id
        ORDER BY s.createdAt DESC
        """
    )
    fun observeAllStudentSummaries(): Flow<List<StudentRegistrationSummary>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getStudentCount(): Int
}
