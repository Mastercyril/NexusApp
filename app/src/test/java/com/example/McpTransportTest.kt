package com.example

import com.example.mcp.redactSecrets
import com.example.mcp.remoteToolLocalName
import com.example.mcp.resolveMcpPostUrl
import com.example.mcp.resolveMcpRpcUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class McpTransportTest {
    @Test
    fun ssePathRewritesToJsonRpcPost() {
        assertEquals(
            "https://nexus-platform-nexus-1b3b.vercel.app/api/mcp",
            resolveMcpRpcUrl("https://nexus-platform-nexus-1b3b.vercel.app/api/mcp/sse")
        )
        assertEquals(
            "https://example.com/api/mcp",
            resolveMcpRpcUrl("https://example.com/api/mcp")
        )
    }

    @Test
    fun relativeEndpointKeepsQueryKeyAndRedactsIt() {
        val post = resolveMcpPostUrl(
            "https://example.com/api/mcp/sse?key=secret-value",
            "/api/mcp/message?sessionId=abc"
        )
        assertTrue(post.startsWith("https://example.com/api/mcp/message"))
        assertTrue(post.contains("sessionId=abc"))
        assertTrue(post.contains("key=secret-value"))
        val redacted = redactSecrets(post)
        assertFalse(redacted.contains("secret-value"))
        assertTrue(redacted.contains("key=***"))
    }

    @Test
    fun absoluteEndpointIsUsedAsIs() {
        val post = resolveMcpPostUrl(
            "https://example.com/api/mcp/sse",
            "https://example.com/messages?sessionId=xyz"
        )
        assertEquals("https://example.com/messages?sessionId=xyz", post)
    }

    @Test
    fun bearerAndHeaderValuesAreRedacted() {
        val redacted = redactSecrets("Authorization: Bearer super-secret-token x-nexus-key=another-secret")
        assertFalse(redacted.contains("super-secret-token"))
        assertFalse(redacted.contains("another-secret"))
    }

    @Test
    fun remoteToolNamesAreQualifiedByServer() {
        assertEquals("nexus__search_memory", remoteToolLocalName("Nexus", "search_memory"))
    }
}
