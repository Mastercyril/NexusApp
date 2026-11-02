package com.example.nexus

import android.content.Context
import com.example.memory.UserMemoryRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import java.io.IOException

/**
 * Pushes unsynced memories and enabled skills, then applies the pull and
 * stores the server's `now` as the next `since` cursor.
 */
class NexusSyncCoordinator(private val context: Context) {
    suspend fun syncActiveUser(): String = mutex.withLock {
        val appContext = context.applicationContext
        val key = NexusCredentialStore(appContext).getKey()
        if (key.isBlank()) {
            val message = "Add a Nexus key in Settings to sync"
            NexusSkillStore.setStatus(appContext, message)
            return message
        }
        val repo = UserMemoryRepository.getInstance(appContext)
        repo.ensureInitialSeedData()
        val user = repo.activeProfileOnce()
        if (user == null) {
            val message = "No active user to sync"
            NexusSkillStore.setStatus(appContext, message)
            return message
        }
        val memories = repo.listMemories(user.userId)
        val skills = NexusSkillStore.load(appContext)
        val since = NexusSkillStore.since(appContext, user.userId)
        val unsynced = memories.filter { it.remoteId.isNullOrBlank() }
        val memoryJson = JSONArray()
        unsynced.forEach { memoryJson.put(memoryToPushJson(it)) }
        val skillJson = JSONArray()
        skills.filter { it.isEnabled }.forEach { skillJson.put(skillToPushJson(it)) }

        val client = NexusSyncClient(key)
        val response = try {
            client.push(user.userId, since, memoryJson, skillJson)
        } catch (e: NexusSyncClient.AuthRejectedException) {
            val message = "Nexus key was rejected"
            NexusSkillStore.setStatus(appContext, message)
            throw e
        } catch (e: IOException) {
            val message = e.message?.take(160) ?: "Nexus sync failed"
            NexusSkillStore.setStatus(appContext, message)
            throw e
        }
        if (response.has("ok") && !response.optBoolean("ok", false)) {
            val message = response.optString("error", "Nexus sync was rejected").take(160)
            NexusSkillStore.setStatus(appContext, message)
            throw IOException(message)
        }

        val syncedAt = System.currentTimeMillis()
        val pushedMemories = response.optJSONObject("pushed")?.optJSONArray("memories")
        if (pushedMemories != null) {
            for (i in 0 until pushedMemories.length()) {
                val item = pushedMemories.optJSONObject(i) ?: continue
                val clientId = item.optString("client_id")
                if (clientId.isBlank()) continue
                val remoteId = item.optString("id").ifBlank { null }
                repo.markMemorySynced(clientId, remoteId, syncedAt)
            }
        }

        val pull = if (response.has("pull") || response.has("memories") || response.has("skills")) {
            pullSection(response)
        } else {
            pullSection(client.pull(user.userId, since))
        }
        val fresh = repo.listMemories(user.userId)
        val remoteMemories = parseRemoteMemories(pull.optJSONArray("memories"))
        val merged = remoteMemories.map { remote ->
            val existing = fresh.find { memory ->
                memory.remoteId == remote.id || memory.memoryId == remote.id || remote.clientIds.contains(memory.memoryId)
            }
            mergeRemoteMemory(user.userId, existing, remote, syncedAt)
        }
        if (merged.isNotEmpty()) repo.upsertMemories(merged)

        val remoteSkills = parseRemoteSkills(pull.optJSONArray("skills"))
        if (remoteSkills.isNotEmpty() || skills.isNotEmpty()) {
            NexusSkillStore.save(appContext, mergeSkills(skills, remoteSkills))
        }

        val now = response.optString("now").ifBlank { pull.optString("now") }
        if (now.isNotBlank()) NexusSkillStore.setSince(appContext, user.userId, now)
        val rejected = response.optJSONObject("pushed")?.opt("rejected")
        val rejectedCount = when (rejected) {
            is JSONArray -> rejected.length()
            is Number -> rejected.toInt()
            else -> 0
        }
        val message = buildString {
            append("Synced")
            if (now.isNotBlank()) append(" ").append(now)
            append(" · ").append(unsynced.size).append(" pushed")
            if (rejectedCount > 0) append(" · ").append(rejectedCount).append(" rejected")
        }
        NexusSkillStore.setStatus(appContext, message)
        message
    }

    companion object {
        private val mutex = Mutex()
    }
}
