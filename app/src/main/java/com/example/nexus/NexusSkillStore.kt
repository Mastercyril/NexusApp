package com.example.nexus

import android.content.Context
import com.example.mcp.McpSkill
import org.json.JSONArray
import org.json.JSONObject

/**
 * Non-secret sync cursor, status, and skill snapshot. The API key stays in
 * [NexusCredentialStore].
 */
object NexusSkillStore {
    private const val PREFS = "nexus_sync_state"
    private const val SKILLS = "skills_json"
    private const val STATUS = "last_status"
    private const val SINCE_PREFIX = "since_"

    fun load(context: Context): List<McpSkill> {
        val raw = prefs(context).getString(SKILLS, null) ?: return emptyList()
        return runCatching { skillsFromJson(JSONArray(raw)) }.getOrDefault(emptyList())
    }

    fun save(context: Context, skills: List<McpSkill>) {
        prefs(context).edit().putString(SKILLS, skillsToJson(skills).toString()).apply()
    }

    fun since(context: Context, userId: String): String? {
        return prefs(context).getString(SINCE_PREFIX + userId, null)?.ifBlank { null }
    }

    fun setSince(context: Context, userId: String, since: String) {
        prefs(context).edit().putString(SINCE_PREFIX + userId, since).apply()
    }

    fun status(context: Context): String {
        return prefs(context).getString(STATUS, "Not synced yet") ?: "Not synced yet"
    }

    fun setStatus(context: Context, status: String) {
        prefs(context).edit().putString(STATUS, status.take(180)).apply()
    }

    fun skillsToJson(skills: List<McpSkill>): JSONArray {
        val array = JSONArray()
        for (skill in skills) {
            array.put(
                JSONObject()
                    .put("id", skill.id)
                    .put("name", skill.name)
                    .put("category", skill.category)
                    .put("description", skill.description)
                    .put("systemPromptInjection", skill.systemPromptInjection)
                    .put("triggerKeywords", JSONArray(skill.triggerKeywords))
                    .put("proficiencyScore", skill.proficiencyScore)
                    .put("isEnabled", skill.isEnabled)
            )
        }
        return array
    }

    fun skillsFromJson(array: JSONArray): List<McpSkill> {
        val skills = mutableListOf<McpSkill>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val name = obj.optString("name")
            if (name.isBlank()) continue
            skills.add(
                McpSkill(
                    id = obj.optString("id").ifBlank { stableSkillId(name) },
                    name = name,
                    category = obj.optString("category").ifBlank { "General" },
                    description = obj.optString("description"),
                    systemPromptInjection = obj.optString("systemPromptInjection"),
                    triggerKeywords = jsonStringList(obj.opt("triggerKeywords")),
                    proficiencyScore = obj.optDouble("proficiencyScore", 0.85),
                    isEnabled = if (obj.has("isEnabled")) obj.optBoolean("isEnabled", true) else true
                )
            )
        }
        return skills
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

internal fun stableSkillId(name: String): String {
    val slug = name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "skill" }
    return "nxskill_$slug"
}

internal fun jsonStringList(value: Any?): List<String> {
    return when (value) {
        is JSONArray -> (0 until value.length()).map { value.optString(it) }.map { it.trim() }.filter { it.isNotEmpty() }
        is String -> value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        else -> emptyList()
    }
}
