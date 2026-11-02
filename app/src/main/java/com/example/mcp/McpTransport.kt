package com.example.mcp

import com.example.nexus.NexusConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request

/**
 * Pure helpers for the legacy MCP HTTP+SSE transport (protocol 2024-11-05).
 * Secrets are redacted before anything is logged or shown.
 */
internal fun redactSecrets(text: String): String {
    return text
        .replace(Regex("([?&]key=)[^&\\s\"']+"), "$1***")
        .replace(Regex("(Bearer\\s+)\\S+"), "$1***")
        .replace(Regex("(x-nexus-key\"?\\s*[:=]\\s*\"?)[^\"\\s,}]+", RegexOption.IGNORE_CASE), "$1***")
}

internal fun resolveMcpPostUrl(sseUrl: String, endpointEvent: String): String {
    val raw = endpointEvent.trim().trim('"').trim()
    val base = sseUrl.toHttpUrlOrNull()
    val resolved = when {
        raw.startsWith("http://") || raw.startsWith("https://") -> raw
        base != null -> base.resolve(raw)?.toString() ?: raw
        else -> raw
    }
    val key = base?.queryParameter("key") ?: return resolved
    val target = resolved.toHttpUrlOrNull() ?: return resolved
    if (target.queryParameter("key") != null) return resolved
    return target.newBuilder().addQueryParameter("key", key).build().toString()
}

internal fun applyMcpAuth(builder: Request.Builder, sseUrl: String, bearer: String?) {
    builder.header("Mcp-Protocol-Version", "2024-11-05")
    val token = bearer?.trim().orEmpty()
    if (token.isEmpty()) return
    builder.header("Authorization", "Bearer $token")
    val host = sseUrl.toHttpUrlOrNull()?.host
    if (host == NexusConfig.HOST) {
        builder.header("x-nexus-key", token)
    }
}

internal fun remoteToolLocalName(serverName: String, remoteName: String): String {
    val slug = serverName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "remote" }
    return "${slug}__$remoteName"
}
