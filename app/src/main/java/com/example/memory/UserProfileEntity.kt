package com.example.memory

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing an individual user profile for localized, isolated
 * long-term memory, custom quantum preferences, and research history.
 */
@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val roleOrTitle: String,
    val avatarColorHex: String,
    val preferredBackend: String = "IBM Brisbane",
    val bioNotes: String = "",
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
