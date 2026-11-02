package com.example.memory

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Categories for individual user long-term memory.
 */
enum class MemoryCategory(val displayName: String, val iconKey: String) {
    PREFERENCE("Preference", "tune"),
    FACTUAL("Factual Knowledge", "info"),
    CIRCUIT_EXPERIMENT("Circuit & QSAM Run", "memory"),
    RESEARCH_NOTE("Research & ARQQ Note", "science"),
    EPISODIC_SUMMARY("Episodic Session", "chat")
}

/**
 * LongTermMemoryEntity: Stores user-specific durable memories, learned quantum facts,
 * favorite circuits, ARQQ tuning parameters, and cognitive session milestones.
 */
@Entity(
    tableName = "long_term_memories",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["category"]),
        Index(value = ["createdAt"])
    ]
)
data class LongTermMemoryEntity(
    @PrimaryKey val memoryId: String = UUID.randomUUID().toString(),
    val userId: String,
    val category: String, // String representation of MemoryCategory
    val title: String,
    val content: String,
    val tags: String = "", // Comma-separated token tags
    val qasScore: Double = 0.95, // 13th Chamber Quantum Alignment Score
    val source: String = "USER_DIRECT", // "USER_DIRECT", "AI_EXTRACTED", "CIRCUIT_LAB", "EVOLUTION_RAG"
    val recallCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastRecalledAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null,
    val remoteId: String? = null
)
