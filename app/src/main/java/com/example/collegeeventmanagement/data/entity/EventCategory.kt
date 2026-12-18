package com.example.collegeeventmanagement.data.entity

/**
 * Supported college event categories used for filtering, badges, and theming.
 */
enum class EventCategory(val displayName: String) {
    CULTURAL("Cultural"),
    SPORTS("Sports"),
    TECHNICAL("Technical"),
    WORKSHOPS("Workshops");

    companion object {
        fun fromValue(value: String): EventCategory {
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: TECHNICAL
        }
    }
}
