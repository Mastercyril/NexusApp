package com.example.nexus

import com.example.mcp.McpServerLink

/**
 * Live Quantum Nexus backend. The API key is never stored here; the user
 * enters it in Settings and it is kept in encrypted preferences.
 */
object NexusConfig {
    const val BASE_URL = "https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/"
    const val HOST = "quantumnexus-josephdougherty483-7465s-projects.vercel.app"
    const val SSE_URL = "https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/api/mcp/sse"
    const val SERVER_ID = "nexus"
    const val SERVER_NAME = "Nexus"
    const val CLIENT_VERSION = "1.1"
    const val SOURCE_ANDROID = "android"

    fun serverLink(bearer: String? = null): McpServerLink {
        val key = bearer?.trim().orEmpty()
        return McpServerLink(
            id = SERVER_ID,
            serverName = SERVER_NAME,
            transportType = "HTTP / SSE",
            endpointUrl = SSE_URL,
            isConnected = false,
            discoveredToolsCount = 0,
            bearerToken = key.ifBlank { null },
            statusMessage = if (key.isBlank()) "Enter the Nexus key in Settings" else null
        )
    }
}
