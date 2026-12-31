package com.example.mcp

import com.example.nexus.NexusConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * MCP JSON-RPC 2.0 client over HTTP POST.
 *
 * Talks to a Streamable HTTP / JSON-RPC endpoint such as `/api/mcp`:
 * initialize, notifications/initialized, tools/list, and tools/call.
 * Reconnects when a request fails so the Skills & MCP panel can recover.
 */
class McpSseClient(
    private val scope: CoroutineScope,
    private val httpClient: OkHttpClient = defaultClient()
) {
    data class DiscoveredTool(val name: String, val description: String, val schema: String)

    interface Callbacks {
        fun onTools(serverId: String, tools: List<DiscoveredTool>)
        fun onStatus(serverId: String, connected: Boolean, toolCount: Int, message: String?)
        fun onLog(direction: MessageDirection, method: String, payload: String)
    }

    private val sessions = ConcurrentHashMap<String, Session>()

    fun start(link: McpServerLink, callbacks: Callbacks) {
        stop(link.id)
        val session = Session(link, callbacks)
        sessions[link.id] = session
        session.open()
    }

    fun stop(serverId: String) {
        sessions.remove(serverId)?.shutdown()
    }

    suspend fun callTool(serverId: String, toolName: String, arguments: Map<String, Any?>): Pair<Boolean, String> {
        val session = sessions[serverId] ?: return false to "MCP server is not connected"
        return session.callTool(toolName, arguments)
    }

    private inner class Session(
        private val link: McpServerLink,
        private val callbacks: Callbacks
    ) {
        private val stopped = AtomicBoolean(false)
        private val generation = AtomicInteger(0)
        private val nextId = AtomicInteger(0)
        @Volatile private var postUrl: String? = null
        @Volatile private var ready = false
        @Volatile private var reconnectJob: Job? = null
        private var failures = 0

        fun open() {
            val gen = generation.incrementAndGet()
            postUrl = resolveMcpRpcUrl(link.endpointUrl)
            ready = false
            scope.launch { handshake(gen) }
        }

        fun shutdown() {
            stopped.set(true)
            generation.incrementAndGet()
            reconnectJob?.cancel()
            ready = false
        }

        suspend fun callTool(toolName: String, arguments: Map<String, Any?>): Pair<Boolean, String> {
            val deadline = System.currentTimeMillis() + 20_000
            while (!ready && !stopped.get() && System.currentTimeMillis() < deadline) {
                delay(50)
            }
            if (!ready || postUrl == null) return false to "MCP session is not ready"
            val params = JSONObject()
                .put("name", toolName)
                .put("arguments", argumentsToJson(arguments))
            val response = try {
                rpc("tools/call", params, notify = false)
            } catch (e: Exception) {
                return false to "tools/call failed"
            }
            val error = response?.optJSONObject("error")
            if (error != null) {
                return false to error.optString("message", "tools/call failed").take(400)
            }
            val result = response?.optJSONObject("result") ?: return false to "Empty tools/call result"
            val text = extractToolText(result)
            return !result.optBoolean("isError", false) to text
        }

        private suspend fun handshake(gen: Int) {
            try {
                if (stopped.get() || gen != generation.get()) return
                val init = rpc("initialize", initializeParams(), notify = false)
                val result = init?.optJSONObject("result")
                val error = init?.optJSONObject("error")
                if (result == null && error != null) {
                    val message = error.optString("message").take(160).ifBlank { "initialize failed" }
                    callbacks.onStatus(link.id, false, 0, message)
                    scheduleReconnect(clean = false)
                    return
                }
                runCatching { rpc("notifications/initialized", JSONObject(), notify = true) }
                val tools = listAllTools()
                if (stopped.get() || gen != generation.get()) return
                if (tools.isEmpty() && result == null) {
                    callbacks.onStatus(link.id, false, 0, "MCP handshake failed")
                    scheduleReconnect(clean = false)
                    return
                }
                ready = true
                failures = 0
                callbacks.onTools(link.id, tools)
                callbacks.onStatus(link.id, true, tools.size, null)
            } catch (e: Exception) {
                if (!stopped.get() && gen == generation.get()) {
                    val message = when {
                        e.message?.contains("401") == true -> "Unauthorized. Check the Nexus key in Settings."
                        e.message?.contains("403") == true -> "Unauthorized. Check the Nexus key in Settings."
                        else -> e.message?.take(160)?.ifBlank { null } ?: "MCP handshake failed"
                    }
                    callbacks.onStatus(link.id, false, 0, message)
                    scheduleReconnect(clean = false)
                }
            }
        }

        private suspend fun listAllTools(): List<DiscoveredTool> {
            val all = mutableListOf<DiscoveredTool>()
            var cursor: String? = null
            var pages = 0
            do {
                val params = JSONObject()
                if (!cursor.isNullOrBlank()) params.put("cursor", cursor)
                val response = rpc("tools/list", params, notify = false)
                val result = response?.optJSONObject("result") ?: break
                all += parseTools(result)
                cursor = result.optString("nextCursor").ifBlank { null }
                pages++
            } while (!cursor.isNullOrBlank() && pages < 5 && all.size < 200)
            return all
        }

        private suspend fun rpc(method: String, params: JSONObject?, notify: Boolean): JSONObject? {
            val id = if (notify) null else nextId.incrementAndGet()
            val payload = JSONObject().put("jsonrpc", "2.0").put("method", method)
            if (id != null) payload.put("id", id)
            if (params != null) payload.put("params", params)
            callbacks.onLog(
                MessageDirection.OUTGOING_RESPONSE,
                method,
                redactSecrets(payload.toString()).take(500)
            )
            val direct = withContext(Dispatchers.IO) { postJson(payload) }
            if (direct != null) {
                callbacks.onLog(
                    MessageDirection.INCOMING_REQUEST,
                    method,
                    redactSecrets(direct.toString()).take(500)
                )
            }
            return direct
        }

        private fun postJson(payload: JSONObject): JSONObject? {
            val url = postUrl ?: throw IOException("MCP endpoint is not known yet")
            val request = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(JSON_MEDIA))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .apply { applyMcpAuth(this, url, link.bearerToken) }
                .build()
            httpClient.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (response.code == 401 || response.code == 403) {
                    throw IOException("MCP POST ${response.code}")
                }
                if (text.isBlank()) {
                    if (!response.isSuccessful) throw IOException("MCP POST ${response.code}")
                    return null
                }
                parseRpcBody(text)?.let { return it }
                if (!response.isSuccessful) throw IOException("MCP POST ${response.code}")
                return null
            }
        }

        private fun scheduleReconnect(clean: Boolean) {
            if (stopped.get()) return
            if (reconnectJob?.isActive == true) return
            if (clean) callbacks.onStatus(link.id, false, 0, "Reconnecting…")
            val delayMs = if (clean) {
                failures = 0
                400L
            } else {
                failures = (failures + 1).coerceAtMost(5)
                1000L * (1 shl (failures - 1).coerceAtMost(4))
            }
            reconnectJob = scope.launch {
                delay(delayMs)
                if (!stopped.get()) open()
            }
        }
    }

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(40, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        private fun initializeParams(): JSONObject {
            return JSONObject()
                .put("protocolVersion", "2024-11-05")
                .put("capabilities", JSONObject())
                .put(
                    "clientInfo",
                    JSONObject()
                        .put("name", "Quantum Nexus Android")
                        .put("version", NexusConfig.CLIENT_VERSION)
                )
        }

        private fun parseTools(result: JSONObject): List<DiscoveredTool> {
            val tools = result.optJSONArray("tools") ?: return emptyList()
            val out = mutableListOf<DiscoveredTool>()
            for (i in 0 until tools.length()) {
                val tool = tools.optJSONObject(i) ?: continue
                val name = tool.optString("name")
                if (name.isBlank()) continue
                val schema = tool.optJSONObject("inputSchema")?.toString()
                    ?: tool.optJSONObject("parameters")?.toString()
                    ?: "{\"type\":\"object\",\"properties\":{\"input\":{\"type\":\"string\"}}}"
                out.add(DiscoveredTool(name, tool.optString("description"), schema))
            }
            return out
        }

        private fun argumentsToJson(arguments: Map<String, Any?>): JSONObject {
            val obj = JSONObject()
            for ((key, value) in arguments) {
                when (value) {
                    null -> obj.put(key, JSONObject.NULL)
                    is Number, is Boolean, is String -> obj.put(key, value)
                    is JSONArray, is JSONObject -> obj.put(key, value)
                    else -> obj.put(key, value.toString())
                }
            }
            return obj
        }

        private fun extractToolText(result: JSONObject): String {
            val content = result.optJSONArray("content")
            if (content != null) {
                val parts = mutableListOf<String>()
                for (i in 0 until content.length()) {
                    val item = content.optJSONObject(i) ?: continue
                    val text = item.optString("text")
                    if (text.isNotBlank()) parts.add(text)
                }
                if (parts.isNotEmpty()) return parts.joinToString("\n").take(4000)
            }
            return result.toString().take(4000)
        }

        private fun parseRpcBody(text: String): JSONObject? {
            val trimmed = text.trim()
            if (trimmed.startsWith("{")) return runCatching { JSONObject(trimmed) }.getOrNull()
            val data = trimmed.lineSequence()
                .filter { it.startsWith("data:") }
                .map { it.removePrefix("data:").trim() }
                .filter { it.isNotEmpty() && it != "[DONE]" }
                .joinToString("\n")
            if (data.isBlank()) return null
            return runCatching { JSONObject(data) }.getOrNull()
        }
    }
}
