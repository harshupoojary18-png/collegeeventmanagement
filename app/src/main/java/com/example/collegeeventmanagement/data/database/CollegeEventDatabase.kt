package com.example.collegeeventmanagement.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.collegeeventmanagement.data.dao.EventDao
import com.example.collegeeventmanagement.data.dao.RegistrationDao
import com.example.collegeeventmanagement.data.dao.StudentDao
import com.example.collegeeventmanagement.data.entity.EventCategory
import com.example.collegeeventmanagement.data.entity.EventEntity
import com.example.collegeeventmanagement.data.entity.RegistrationEntity
import com.example.collegeeventmanagement.data.entity.StudentEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Main Room Database holding Students, College Events, and Event Registrations.
 */
@Database(
    entities = [
        StudentEntity::class,
        EventEntity::class,
        RegistrationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CollegeEventDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun eventDao(): EventDao
    abstract fun registrationDao(): RegistrationDao

    suspend fun seedSampleDataIfEmpty() {
        seedMutex.withLock {
            if (eventDao().getEventCount() > 0) return

            val now = System.currentTimeMillis()
            val sampleEvents = listOf(
                EventEntity(
                    title = "Aura Cultural Fest & Battle of Bands",
                    description = "An evening of live college bands, solo dance showcases, street theatre, and cultural fashion walk. Open to all departments with exciting trophies and prizes.",
                    category = EventCategory.CULTURAL.displayName,
                    date = "22 Dec 2026",
                    time = "05:30 PM",
                    venue = "Main Open-Air Amphitheatre",
                    organizer = "Cultural & Arts Council",
                    maxCapacity = 150,
                    createdAt = now - 600_000L
                ),
                EventEntity(
                    title = "CodeSprint 24-Hour Hackathon",
                    description = "Build innovative campus or social impact solutions in teams of 2-4. Mentors from industry, free snacks, and internship interviews for winning teams.",
                    category = EventCategory.TECHNICAL.displayName,
                    date = "26 Dec 2026",
                    time = "09:00 AM",
                    venue = "Innovation Lab, Block C",
                    organizer = "ACM & Coding Club",
                    maxCapacity = 80,
                    createdAt = now - 500_000L
                ),
                EventEntity(
                    title = "Inter-Department Futsal Championship",
                    description = "Fast-paced 5-a-side knockout futsal tournament. Bring your college ID card and sports kit. Refreshments provided for all participating squads.",
                    category = EventCategory.SPORTS.displayName,
                    date = "28 Dec 2026",
                    time = "03:30 PM",
                    venue = "Campus Turf Arena",
                    organizer = "Sports & Athletics Committee",
                    maxCapacity = 60,
                    createdAt = now - 400_000L
                ),
                EventEntity(
                    title = "Jetpack Compose & Android AI Workshop",
                    description = "Hands-on coding workshop covering Material 3 UI design, Room Database architecture, and integrating on-device AI tools in Android apps.",
                    category = EventCategory.WORKSHOPS.displayName,
                    date = "04 Jan 2027",
                    time = "10:30 AM",
                    venue = "Seminar Hall 2, CS Block",
                    organizer = "Google Developer Student Club",
                    maxCapacity = 50,
                    createdAt = now - 300_000L
                ),
                EventEntity(
                    title = "Robotics & IoT Prototyping Bootcamp",
                    description = "Learn sensor interfacing, ESP32 telemetry, and automated rover control in a guided 4-hour lab session. Hardware kits provided on-site.",
                    category = EventCategory.WORKSHOPS.displayName,
                    date = "08 Jan 2027",
                    time = "02:00 PM",
                    venue = "Mechatronics Lab 104",
                    organizer = "Robotics Society",
                    maxCapacity = 40,
                    createdAt = now - 200_000L
                ),
                EventEntity(
                    title = "Annual Classical & Folk Night",
                    description = "Celebrate traditional music, classical vocal recitals, and vibrant folk dances performed by campus clubs and guest artists.",
                    category = EventCategory.CULTURAL.displayName,
                    date = "12 Jan 2027",
                    time = "06:00 PM",
                    venue = "Tagore Auditorium",
                    organizer = "Heritage & Music Society",
                    maxCapacity = 200,
                    createdAt = now - 100_000L
                )
            )
            val insertedEventIds = eventDao().insertEvents(sampleEvents)

            if (studentDao().getStudentCount() == 0) {
                val demoStudentId = studentDao().insertStudent(
                    StudentEntity(
                        fullName = "Aarav Sharma",
                        rollNumber = "CS2024001",
                        department = "Computer Science",
                        year = "3rd Year",
                        email = "student@college.edu",
                        phone = "9876543210",
                        password = "student123",
                        createdAt = now - 700_000L
                    )
                )
                val secondStudentId = studentDao().insertStudent(
                    StudentEntity(
                        fullName = "Priya Nair",
                        rollNumber = "EC2024014",
                        department = "Electronics & Comm.",
                        year = "2nd Year",
                        email = "priya@college.edu",
                        phone = "9812345670",
                        password = "student123",
                        createdAt = now - 650_000L
                    )
                )

                if (insertedEventIds.size >= 4) {
                    registrationDao().insertRegistration(
                        RegistrationEntity(
                            studentId = demoStudentId,
                            eventId = insertedEventIds[1],
                            ticketCode = "EVT-${insertedEventIds[1]}-${demoStudentId}01",
                            registeredAt = now - 90_000L
                        )
                    )
                    registrationDao().insertRegistration(
                        RegistrationEntity(
                            studentId = demoStudentId,
                            eventId = insertedEventIds[3],
                            ticketCode = "EVT-${insertedEventIds[3]}-${demoStudentId}02",
                            registeredAt = now - 60_000L
                        )
                    )
                    registrationDao().insertRegistration(
                        RegistrationEntity(
                            studentId = secondStudentId,
                            eventId = insertedEventIds[0],
                            ticketCode = "EVT-${insertedEventIds[0]}-${secondStudentId}01",
                            registeredAt = now - 30_000L
                        )
                    )
                }
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: CollegeEventDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): CollegeEventDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CollegeEventDatabase::class.java,
                    "college_event_management.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
