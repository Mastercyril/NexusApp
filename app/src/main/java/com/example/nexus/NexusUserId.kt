package com.example.nexus

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale

/**
 * Nexus user ids must match `^[a-z0-9-]{3,64}$`. Local profile ids such as
 * `user_lead_joseph` are normalized before they are sent or compared.
 */
object NexusUserId {
    private val valid = Regex("^[a-z0-9-]{3,64}$")

    fun normalize(raw: String?): String {
        val mapped = raw.orEmpty().trim().lowercase(Locale.US).map { ch ->
            if (ch in 'a'..'z' || ch in '0'..'9' || ch == '-') ch else '-'
        }.joinToString("")
        var value = mapped
        if (value.length > 64) value = value.take(64)
        if (value.length < 3) value = "user-$value"
        if (value.length > 64) value = value.take(64)
        if (!valid.matches(value)) return "user-local"
        return value
    }

    /** Compare a server user field to the id we actually send. */
    fun sameUser(responseUser: String?, localUser: String?): Boolean {
        if (responseUser.isNullOrBlank()) return true
        return normalize(responseUser) == normalize(localUser)
    }
}

internal fun echoedNexusUser(json: JSONObject): String {
    val direct = json.optString("user").ifBlank { json.optString("user_id") }
    if (direct.isNotBlank()) return direct
    val pull = json.optJSONObject("pull") ?: return ""
    return pull.optString("user").ifBlank { pull.optString("user_id") }
}

internal fun requireMatchingUser(json: JSONObject, user: String) {
    val echoed = echoedNexusUser(json)
    if (echoed.isBlank()) return
    if (!NexusUserId.sameUser(echoed, user)) {
        throw IOException("Nexus user did not match")
    }
}

internal fun nexusPushBody(user: String, since: String?, memories: JSONArray, skills: JSONArray): JSONObject {
    val body = JSONObject()
        .put("user", NexusUserId.normalize(user))
        .put("source", NexusConfig.SOURCE_ANDROID)
    if (!since.isNullOrBlank()) body.put("since", since)
    body.put("memories", memories)
    body.put("skills", skills)
    return body
}

internal fun nexusChatBody(user: String, messages: JSONArray): JSONObject {
    return JSONObject()
        .put("source", NexusConfig.SOURCE_ANDROID)
        .put("user", NexusUserId.normalize(user))
        .put("messages", messages)
}

internal const val NEXUS_PUSH_MEMORY_LIMIT = 100

internal fun <T> memoryPushPages(items: List<T>, limit: Int = NEXUS_PUSH_MEMORY_LIMIT): List<List<T>> {
    val pageSize = limit.coerceAtLeast(1)
    if (items.isEmpty()) return listOf(emptyList())
    return items.chunked(pageSize)
}
