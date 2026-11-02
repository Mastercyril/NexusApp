package com.example.nexus

import com.example.mcp.McpSkill
import com.example.memory.LongTermMemoryEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

internal data class RemoteMemory(
    val id: String,
    val kind: String,
    val topic: String,
    val summary: String,
    val details: String,
    val importance: Double?,
    val tags: List<String>,
    val source: String,
    val clientIds: List<String>,
    val tsMillis: Long
)

internal fun memoryToPushJson(memory: LongTermMemoryEntity): JSONObject {
    val tags = memory.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    return JSONObject()
        .put("client_id", memory.memoryId)
        .put("summary", memory.content.ifBlank { memory.title })
        .put("topic", memory.title)
        .put("kind", memory.category)
        .put("importance", memory.qasScore)
        .put("tags", JSONArray(tags))
        .put("details", memory.content)
}

internal fun skillToPushJson(skill: McpSkill): JSONObject {
    return JSONObject()
        .put("name", skill.name)
        .put("category", skill.category)
        .put("triggerKeywords", JSONArray(skill.triggerKeywords))
        .put("systemPromptInjection", skill.systemPromptInjection)
        .put("proficiencyScore", skill.proficiencyScore)
}

internal fun parseRemoteMemories(array: JSONArray?): List<RemoteMemory> {
    if (array == null) return emptyList()
    val memories = mutableListOf<RemoteMemory>()
    for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val id = obj.optString("id")
        if (id.isBlank()) continue
        memories.add(
            RemoteMemory(
                id = id,
                kind = obj.optString("kind"),
                topic = obj.optString("topic"),
                summary = obj.optString("summary"),
                details = obj.optString("details"),
                importance = if (obj.has("importance") && !obj.isNull("importance")) obj.optDouble("importance") else null,
                tags = jsonStringList(obj.opt("tags")),
                source = obj.optString("source"),
                clientIds = jsonStringList(obj.opt("client_ids")),
                tsMillis = parseIsoMillis(obj.optString("ts").ifBlank { obj.optString("updated") })
            )
        )
    }
    return memories
}

internal fun parseRemoteSkills(array: JSONArray?): List<McpSkill> {
    if (array == null) return emptyList()
    return NexusSkillStore.skillsFromJson(array).map { skill ->
        skill.copy(id = skill.id.ifBlank { stableSkillId(skill.name) })
    }
}

internal fun mergeSkills(local: List<McpSkill>, remote: List<McpSkill>): List<McpSkill> {
    val byName = LinkedHashMap<String, McpSkill>()
    for (skill in local) byName[skill.name.lowercase()] = skill
    for (remoteSkill in remote) {
        val key = remoteSkill.name.lowercase()
        val existing = byName[key]
        byName[key] = if (existing == null) {
            remoteSkill.copy(id = stableSkillId(remoteSkill.name))
        } else {
            existing.copy(
                category = remoteSkill.category.ifBlank { existing.category },
                description = remoteSkill.description.ifBlank { existing.description },
                systemPromptInjection = remoteSkill.systemPromptInjection.ifBlank { existing.systemPromptInjection },
                triggerKeywords = remoteSkill.triggerKeywords.ifEmpty { existing.triggerKeywords },
                proficiencyScore = remoteSkill.proficiencyScore
            )
        }
    }
    return byName.values.toList()
}

internal fun mergeRemoteMemory(
    userId: String,
    existing: LongTermMemoryEntity?,
    remote: RemoteMemory,
    syncedAtMillis: Long
): LongTermMemoryEntity {
    val content = listOf(remote.summary, remote.details)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString("\n\n")
    val importance = remote.importance?.let { raw ->
        if (raw > 1.0) (raw / 10.0).coerceIn(0.0, 1.0) else raw.coerceIn(0.0, 1.0)
    }
    val memoryId = existing?.memoryId
        ?: remote.clientIds.firstOrNull { it.isNotBlank() }
        ?: "nx_${remote.id}"
    return LongTermMemoryEntity(
        memoryId = memoryId,
        userId = userId,
        category = remote.kind.ifBlank { existing?.category ?: "FACTUAL" },
        title = remote.topic.ifBlank { existing?.title ?: remote.summary.take(48).ifBlank { "Nexus memory" } },
        content = content.ifBlank { existing?.content ?: remote.summary },
        tags = remote.tags.joinToString(",").ifBlank { existing?.tags ?: "" },
        qasScore = importance ?: existing?.qasScore ?: 0.9,
        source = remote.source.ifBlank { existing?.source ?: "NEXUS" },
        recallCount = existing?.recallCount ?: 0,
        createdAt = existing?.createdAt ?: remote.tsMillis,
        lastRecalledAt = existing?.lastRecalledAt ?: remote.tsMillis,
        syncedAt = syncedAtMillis,
        remoteId = remote.id
    )
}

internal fun parseIsoMillis(value: String): Long {
    if (value.isBlank()) return System.currentTimeMillis()
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )
    for (pattern in patterns) {
        try {
            val format = SimpleDateFormat(pattern, Locale.US)
            format.timeZone = TimeZone.getTimeZone("UTC")
            val parsed = format.parse(value)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
            // try the next pattern
        }
    }
    return System.currentTimeMillis()
}

internal fun pullSection(root: JSONObject): JSONObject {
    return root.optJSONObject("pull") ?: root
}
