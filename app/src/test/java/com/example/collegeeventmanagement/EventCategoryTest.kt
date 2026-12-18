package com.example.collegeeventmanagement

import com.example.collegeeventmanagement.data.entity.EventCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class EventCategoryTest {

    @Test
    fun `fromValue maps all category names case-insensitively`() {
        assertEquals(EventCategory.CULTURAL, EventCategory.fromValue("cultural"))
        assertEquals(EventCategory.SPORTS, EventCategory.fromValue("Sports"))
        assertEquals(EventCategory.TECHNICAL, EventCategory.fromValue("TECHNICAL"))
        assertEquals(EventCategory.WORKSHOPS, EventCategory.fromValue("Workshops"))
    }

    @Test
    fun `fromValue falls back to TECHNICAL for unknown category`() {
        assertEquals(EventCategory.TECHNICAL, EventCategory.fromValue("Unknown"))
    }
}
