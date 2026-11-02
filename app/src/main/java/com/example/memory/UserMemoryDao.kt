package com.example.memory

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for User Profiles and Long-Term Memory.
 */
@Dao
interface UserMemoryDao {

    // --- USER PROFILES ---

    @Query("SELECT * FROM user_profiles ORDER BY createdAt ASC")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles ORDER BY createdAt ASC")
    suspend fun getAllProfilesList(): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles WHERE isActive = 1 LIMIT 1")
    fun getActiveProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfileOnce(): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileById(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE user_profiles SET isActive = 1 WHERE userId = :userId")
    suspend fun setActiveFlag(userId: String)

    @Transaction
    suspend fun switchActiveUser(userId: String) {
        clearActiveFlags()
        setActiveFlag(userId)
    }

    @Query("DELETE FROM user_profiles WHERE userId = :userId")
    suspend fun deleteProfile(userId: String)

    @Query("SELECT COUNT(*) FROM user_profiles")
    suspend fun getProfileCount(): Int

    // --- LONG-TERM MEMORIES ---

    @Query("SELECT * FROM long_term_memories WHERE userId = :userId ORDER BY createdAt DESC")
    fun getMemoriesForUser(userId: String): Flow<List<LongTermMemoryEntity>>

    @Query("SELECT * FROM long_term_memories WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getMemoriesForUserList(userId: String): List<LongTermMemoryEntity>

    @Query("SELECT * FROM long_term_memories WHERE userId = :userId AND category = :category ORDER BY createdAt DESC")
    fun getMemoriesForUserByCategory(userId: String, category: String): Flow<List<LongTermMemoryEntity>>

    @Query("SELECT * FROM long_term_memories WHERE userId = :userId AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    fun searchMemories(userId: String, query: String): Flow<List<LongTermMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: LongTermMemoryEntity)

    @Query("DELETE FROM long_term_memories WHERE memoryId = :memoryId")
    suspend fun deleteMemory(memoryId: String)

    @Query("DELETE FROM long_term_memories WHERE userId = :userId")
    suspend fun clearAllMemoriesForUser(userId: String)

    @Query("UPDATE long_term_memories SET recallCount = recallCount + 1, lastRecalledAt = :timestamp WHERE memoryId = :memoryId")
    suspend fun incrementRecall(memoryId: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE long_term_memories SET remoteId = :remoteId, syncedAt = :syncedAt WHERE memoryId = :memoryId")
    suspend fun markMemorySynced(memoryId: String, remoteId: String?, syncedAt: Long)
}
