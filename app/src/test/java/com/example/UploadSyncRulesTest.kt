package com.example

import com.example.evolution.chunkText
import com.example.evolution.isTextPayload
import com.example.evolution.piecesFromPayload
import com.example.foundation.ChamberFoundationAI
import com.example.mcp.McpEngine
import com.example.mcp.McpToolDefinition
import com.example.nexus.NEXUS_PUSH_MEMORY_LIMIT
import com.example.nexus.NexusUserId
import com.example.nexus.memoryPushPages
import com.example.nexus.nexusChatBody
import com.example.nexus.nexusPushBody
import com.example.nexus.requireMatchingUser
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UploadSyncRulesTest {
    private val ai = ChamberFoundationAI(McpEngine())

    @Test
    fun chunkTextUsesOverlapAndKeepsTheTailPastTwoThousand() {
        val marker = "TAILMARKER"
        val text = "a".repeat(2500) + marker
        val chunks = chunkText(text)
        assertTrue(chunks.size > 1)
        assertEquals(800, chunks.first().length)
        assertEquals(chunks[0].takeLast(100), chunks[1].take(100))
        assertTrue(chunks.all { it.length <= 800 })
        assertTrue(chunks.last().endsWith(marker))
        assertTrue(text.length > 2000)
    }

    @Test
    fun shortAndEmptyText() {
        assertEquals(listOf("hello chamber"), chunkText("hello chamber"))
        assertTrue(chunkText("").isEmpty())
    }

    @Test
    fun zipTextEntriesAreSplitAndBinariesAreSkipped() {
        val long = "quantum-note ".repeat(200)
        assertTrue(long.length > 2000)
        val notes = piecesFromPayload("folder/notes.md", long.toByteArray(Charsets.UTF_8), "zip")
        assertTrue(notes.size > 1)
        assertEquals("notes.md", notes.first().topic)
        assertEquals("zip", notes.first().typeTag)
        assertEquals(800, notes.first().content.length)
        assertTrue(notes.last().content.contains("quantum-note"))
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0, 0, 0, 0)
        assertTrue(piecesFromPayload("diagram.png", png, "zip").isEmpty())
        assertFalse(isTextPayload("diagram.png", png))
        assertFalse(isTextPayload("data.bin", byteArrayOf(1, 0, 2, 3)))
    }

    @Test
    fun userIdNormalizationMatchesServerPattern() {
        assertEquals("user-lead-joseph", NexusUserId.normalize("user_lead_joseph"))
        assertEquals("user-bio-alice", NexusUserId.normalize("User_Bio_Alice"))
        assertEquals("dr--alice-v-", NexusUserId.normalize("Dr. Alice V."))
        assertEquals("already-good", NexusUserId.normalize("already-good"))
        assertEquals("user-ab", NexusUserId.normalize("ab"))
        val pattern = Regex("^[a-z0-9-]{3,64}$")
        for (sample in listOf("user_lead_joseph", "User_Bio_Alice", "ab", "Dr. Alice V.", "", "!!!")) {
            val normalized = NexusUserId.normalize(sample)
            assertTrue("$sample -> $normalized", pattern.matches(normalized))
            assertEquals(normalized, NexusUserId.normalize(normalized))
        }
    }

    @Test
    fun serverUserIsComparedToTheNormalizedId() {
        val local = "user_lead_joseph"
        assertTrue(NexusUserId.sameUser("user-lead-joseph", local))
        assertTrue(NexusUserId.sameUser("user_lead_joseph", local))
        assertFalse(NexusUserId.sameUser("other-user", local))
        requireMatchingUser(JSONObject().put("user", "user-lead-joseph"), local)
        requireMatchingUser(JSONObject().put("ok", true), local)
        requireMatchingUser(JSONObject().put("pull", JSONObject().put("user", "user-lead-joseph")), local)
        try {
            requireMatchingUser(JSONObject().put("user", "someone-else"), local)
            fail("mismatched user should be rejected")
        } catch (e: IOException) {
            assertTrue(e.message!!.contains("did not match"))
        }
    }

    @Test
    fun pushAndChatBodiesSendTheNormalizedUser() {
        val push = nexusPushBody("user_lead_joseph", "2026-01-01T00:00:00Z", JSONArray(), JSONArray())
        assertEquals("user-lead-joseph", push.getString("user"))
        assertTrue(Regex("^[a-z0-9-]{3,64}$").matches(push.getString("user")))
        val chat = nexusChatBody(
            "user_quant_marcus",
            JSONArray().put(JSONObject().put("role", "user").put("content", "hi"))
        )
        assertEquals("user-quant-marcus", chat.getString("user"))
    }

    @Test
    fun memorySearchAndSaveArguments() {
        val search = ai.argumentsForRemoteTool(
            tool(
                "nexus__memory_search",
                "memory_search",
                """{"type":"object","properties":{"user":{"type":"string"},"query":{"type":"string"},"since":{"type":"string"}}}"""
            ),
            "chamber constant",
            "user_lead_joseph"
        )
        assertEquals("user-lead-joseph", search["user"])
        assertEquals("chamber constant", search["query"])
        assertFalse(search.containsKey("since"))

        val save = ai.argumentsForRemoteTool(
            tool(
                "nexus__memory_save",
                "memory_save",
                """{"type":"object","properties":{"user":{"type":"string"},"summary":{"type":"string"},"prompt":{"type":"string"}}}"""
            ),
            "remember the codex",
            "user_lead_joseph"
        )
        assertEquals("user-lead-joseph", save["user"])
        assertEquals("remember the codex", save["summary"])
        assertFalse(save.containsKey("prompt"))
    }

    @Test
    fun schemaUserIsFilledAndReservedFieldsAreNotChatText() {
        val schema = """
            {"type":"object","properties":{
              "user":{"type":"string"},
              "since":{"type":"string"},
              "client_id":{"type":"string"},
              "kind":{"type":"string","enum":["fact","note"]},
              "prompt":{"type":"string"}
            }}
        """.trimIndent()
        val args = ai.argumentsForRemoteTool(
            McpToolDefinition(name = "custom_remote", description = "d", parametersJsonSchema = schema),
            "hello there",
            "User_Bio_Alice"
        )
        assertEquals("user-bio-alice", args["user"])
        assertEquals("hello there", args["prompt"])
        assertFalse(args.containsKey("since"))
        assertFalse(args.containsKey("client_id"))
        assertFalse(args.containsKey("kind"))
    }

    @Test
    fun chatTextMapsToQueryWhenPromptIsAbsent() {
        val schema = """{"type":"object","properties":{"user":{"type":"string"},"query":{"type":"string"}}}"""
        val args = ai.argumentsForRemoteTool(
            McpToolDefinition(name = "lookup", description = "d", parametersJsonSchema = schema),
            "bell state",
            "user_lead_joseph"
        )
        assertEquals("user-lead-joseph", args["user"])
        assertEquals("bell state", args["query"])
    }

    @Test
    fun pushesArePagedAtTheServerLimit() {
        assertEquals(100, NEXUS_PUSH_MEMORY_LIMIT)
        val pages = memoryPushPages((1..250).toList())
        assertEquals(listOf(100, 100, 50), pages.map { it.size })
        assertEquals(1, memoryPushPages(emptyList<Int>()).size)
        assertTrue(memoryPushPages(emptyList<Int>()).single().isEmpty())
    }

    private fun tool(name: String, remote: String, schema: String) = McpToolDefinition(
        name = name,
        description = remote,
        parametersJsonSchema = schema,
        remoteToolName = remote
    )
}
