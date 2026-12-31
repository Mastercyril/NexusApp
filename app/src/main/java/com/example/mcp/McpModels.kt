package com.example.mcp

/**
 * Model Context Protocol (MCP) data specifications.
 */
data class McpToolDefinition(
    val name: String,
    val description: String,
    val parametersJsonSchema: String,
    val isCustom: Boolean = false,
    val isEnabled: Boolean = true,
    val customHandlerCode: String? = null,
    val remoteServerId: String? = null,
    val remoteToolName: String? = null
)

data class McpToolCall(
    val toolName: String,
    val arguments: Map<String, Any?>,
    val callId: String = java.util.UUID.randomUUID().toString()
)

data class McpToolResult(
    val callId: String,
    val toolName: String,
    val isSuccess: Boolean,
    val outputText: String,
    val executionTimeMs: Long
)

data class McpResource(
    val uri: String,
    val name: String,
    val mimeType: String,
    val description: String
)

data class McpJsonRpcMessage(
    val timestamp: Long = System.currentTimeMillis(),
    val direction: MessageDirection,
    val method: String,
    val payloadJson: String
)

enum class MessageDirection {
    INCOMING_REQUEST,
    OUTGOING_RESPONSE,
    INTERNAL_DISPATCH
}

data class McpChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val toolCalls: List<McpToolCall> = emptyList(),
    val toolResults: List<McpToolResult> = emptyList(),
    val sRouteWinner: String? = null,
    val qasScore: Double? = null
)

enum class MessageSender {
    USER,
    QAI_FOUNDATION_AI,
    SYSTEM_MCP_HOST
}

/**
 * Skill Mode: Teaches and refines new domain knowledge and reasoning capabilities into the model.
 */
data class McpSkill(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val category: String,
    val description: String,
    val systemPromptInjection: String,
    val triggerKeywords: List<String>,
    val proficiencyScore: Double = 0.85,
    val isEnabled: Boolean = true
)

/**
 * MCP Link: External MCP server connection specification.
 */
data class McpServerLink(
    val id: String = java.util.UUID.randomUUID().toString(),
    val serverName: String,
    val transportType: String = "JSON-RPC / HTTP",
    val endpointUrl: String,
    val isConnected: Boolean = true,
    val discoveredToolsCount: Int = 3,
    val bearerToken: String? = null,
    val statusMessage: String? = null
) {
    override fun toString(): String {
        return "McpServerLink(id=$id, serverName=$serverName, url=${redactSecrets(endpointUrl)}, connected=$isConnected, tools=$discoveredToolsCount)"
    }
}
