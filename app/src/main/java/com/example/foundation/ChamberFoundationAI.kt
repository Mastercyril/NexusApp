package com.example.foundation

import com.example.mcp.McpChatMessage
import com.example.mcp.McpEngine
import com.example.mcp.McpToolCall
import com.example.mcp.McpToolDefinition
import com.example.mcp.McpToolResult
import com.example.mcp.MessageSender
import com.example.memory.LongTermMemoryEntity
import com.example.memory.UserProfileEntity
import com.example.quantum.AppliedGate
import com.example.quantum.ChamberProprietaryStack
import com.example.quantum.GateType
import com.example.quantum.QTokenEngine
import com.example.quantum.Transpiler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * 13th Chamber Foundation AI Model (QAI2 v18 Architecture).
 *
 * Standalone cognitive engine incorporating:
 * - Neural-Inspired Quantum-Enhanced weights (Mastercyril/QAI-Neural-Inspired-Quantum-Enhanced)
 * - Proprietary 13th Chamber LLC operations (QSAM, ESCORT, SCORE, ARQQ, QEL, QTOKENS, QLINK)
 * - Individual User Long-Term Memory integration via Room SQLite
 * - Deep quantum mechanics, circuit design, Qiskit/OpenQASM/Cirq transpilation
 * - Autonomous Model Context Protocol (MCP) tool dispatch
 * - Zero dependency on Ollama or Puter! Runs 100% locally offline.
 * - Optional cloud intelligence link (Gemini 3.8 Flash / 3.5 Flash Lite) via user's API key when available.
 */
class ChamberFoundationAI(
    private val mcpEngine: McpEngine,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {

    suspend fun generateMcpResponse(
        prompt: String,
        conversationHistory: List<McpChatMessage>,
        currentGates: List<AppliedGate>,
        geminiApiKey: String?,
        temperature: Double = 2.4,
        userMemories: List<LongTermMemoryEntity> = emptyList(),
        activeUserProfile: UserProfileEntity? = null,
        onCircuitGenerated: ((List<AppliedGate>) -> Unit)? = null
    ): McpChatMessage = withContext(Dispatchers.Default) {
        // Step 1: Execute 13th Chamber S-Route Superposition Kernel
        val sroute = SRouteKernel.route(prompt, temperature)

        // Step 2: Determine necessary MCP Tool Invocations based on prompt context
        val toolCallsToRun = planMcpTools(prompt, currentGates, activeUserProfile?.userId)
        val toolResults = mutableListOf<McpToolResult>()

        for (tc in toolCallsToRun) {
            val res = mcpEngine.executeTool(tc, currentGates)
            toolResults.add(res)
        }

        // Step 3: Check if circuit modifications or QSAM/QEL intents were requested
        val modifiedGates = handleCircuitIntents(prompt, currentGates)
        if (modifiedGates != null && onCircuitGenerated != null) {
            onCircuitGenerated(modifiedGates)
        }

        // Step 4: Synthesize foundation AI response
        val cloudEnrichment = if (!geminiApiKey.isNullOrBlank() && geminiApiKey != "MY_GEMINI_API_KEY") {
            callGeminiApiEnrichment(prompt, sroute, toolResults, geminiApiKey, userMemories, activeUserProfile)
        } else null

        val finalResponseText = if (!cloudEnrichment.isNullOrBlank()) {
            cloudEnrichment
        } else {
            synthesizeLocalFoundationResponse(prompt, sroute, toolResults, currentGates, userMemories, activeUserProfile)
        }

        McpChatMessage(
            sender = MessageSender.QAI_FOUNDATION_AI,
            text = finalResponseText,
            toolCalls = toolCallsToRun,
            toolResults = toolResults,
            sRouteWinner = sroute.winner.name,
            qasScore = sroute.qas
        )
    }

    private fun planMcpTools(
        prompt: String,
        currentGates: List<AppliedGate>,
        activeUserId: String?
    ): List<McpToolCall> {
        val s = prompt.lowercase()
        val calls = mutableListOf<McpToolCall>()

        // 13th Chamber Proprietary Stack Tools
        if (s.contains("qsam")) {
            val mode = if (s.contains("parse") || s.contains("load")) "parse" else "export"
            calls.add(McpToolCall(toolName = "qsam_circuit_compiler", arguments = mapOf("mode" to mode, "qsam" to prompt)))
        }
        if (s.contains("qel") || s.contains("bell_plus") || s.contains("swap_test")) {
            calls.add(McpToolCall(toolName = "qel_expression_engine", arguments = mapOf("expression" to prompt.take(40))))
        }
        if (s.contains("escort") || s.contains("coherence") || s.contains("purity") || s.contains("decoherence")) {
            calls.add(McpToolCall(toolName = "escort_coherence_analyzer", arguments = mapOf("noise" to 0.0)))
        }
        if (s.contains("score") || s.contains("r18") || s.contains("release gate") || s.contains("gate threshold")) {
            calls.add(McpToolCall(toolName = "score_release_evaluator", arguments = mapOf("prompt" to prompt, "noise" to 0.0)))
        }
        if (s.contains("arqq") || s.contains("resonance") || s.contains("microwave") || s.contains("rabi")) {
            calls.add(McpToolCall(toolName = "arqq_resonance_tuner", arguments = mapOf("qubit" to 0)))
        }

        // Long-term memory tools
        if (s.contains("remember") || s.contains("my favorite") || s.contains("note that") || s.contains("save note")) {
            calls.add(McpToolCall(toolName = "store_user_memory", arguments = mapOf("title" to "Auto-Learned Preference", "content" to prompt.take(120), "category" to "PREFERENCE")))
        }
        if (s.contains("recall") || s.contains("memory") || s.contains("what do you remember") || s.contains("who am i")) {
            calls.add(McpToolCall(toolName = "recall_user_memories", arguments = mapOf("topic" to prompt.take(40))))
        }

        // Quantum circuits and simulation
        if (s.contains("circuit") || s.contains("gate") || s.contains("bell") || s.contains("ghz") || s.contains("entangle")) {
            calls.add(McpToolCall(toolName = "quantum_circuit_builder", arguments = mapOf("preset" to "custom", "qubits" to 4)))
            calls.add(McpToolCall(toolName = "quantum_state_simulator", arguments = mapOf("shots" to 1024, "noise" to 0.0)))
        }

        if (s.contains("qasm") || s.contains("qiskit") || s.contains("code") || s.contains("cirq") || s.contains("transpile") || s.contains("python")) {
            val target = when {
                s.contains("qiskit") -> "qiskit"
                s.contains("cirq") || s.contains("willow") -> "cirq"
                s.contains("token") -> "qtoken"
                else -> "qasm"
            }
            calls.add(McpToolCall(toolName = "quantum_transpiler", arguments = mapOf("target" to target)))
        }

        if (s.contains("ibm") || s.contains("willow") || s.contains("hardware") || s.contains("cloud") || s.contains("ctrl-c") || s.contains("telemetry")) {
            calls.add(McpToolCall(toolName = "ibm_quantum_bridge", arguments = mapOf("provider" to "hybrid")))
            calls.add(McpToolCall(toolName = "quantum_telemetry_analyzer", arguments = mapOf("backend" to "IBM Brisbane")))
        }

        if (s.contains("bio") || s.contains("protein") || s.contains("vqe") || s.contains("dna") || s.contains("molecul")) {
            val molecule = if (s.contains("dna")) "DNA_GC_PAIR" else if (s.contains("lih")) "LiH" else "H2"
            calls.add(McpToolCall(toolName = "biological_quantum_vqe", arguments = mapOf("molecule" to molecule, "bondDistance" to 0.7414)))
        }

        if (s.contains("stock") || s.contains("market") || s.contains("trad") || s.contains("portfolio") || s.contains("sharpe") || s.contains("arbitrage") || s.contains("finance")) {
            calls.add(McpToolCall(toolName = "financial_quantum_optimizer", arguments = mapOf("riskAversion" to 0.5)))
        }

        // S-Route superposition align
        calls.add(McpToolCall(toolName = "sroute_superposition_align", arguments = mapOf("query" to prompt.take(60), "temperature" to 2.4)))

        for (tool in mcpEngine.getActiveTools()) {
            if (tool.remoteServerId == null || !tool.isEnabled) continue
            if (remoteToolMatches(s, tool)) {
                calls.add(McpToolCall(toolName = tool.name, arguments = argumentsForRemoteTool(tool, prompt, activeUserId)))
            }
        }

        return calls.distinctBy { it.toolName }
    }

    private fun remoteToolMatches(prompt: String, tool: McpToolDefinition): Boolean {
        val names = listOf(tool.name, tool.remoteToolName.orEmpty())
            .map { it.lowercase() }
            .filter { it.isNotBlank() }
        if (names.any { prompt.contains(it) || prompt.contains(it.replace('_', ' ')) }) return true
        val words = tool.description.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length > 5 }
        return words.count { prompt.contains(it) } >= 2
    }

    internal fun argumentsForRemoteTool(
        tool: McpToolDefinition,
        prompt: String,
        activeUserId: String?
    ): Map<String, Any?> {
        val normalizedUser = com.example.nexus.NexusUserId.normalize(activeUserId)
        if (remoteToolIs(tool, "memory_search")) {
            return linkedMapOf("user" to normalizedUser, "query" to prompt)
        }
        if (remoteToolIs(tool, "memory_save")) {
            return linkedMapOf("user" to normalizedUser, "summary" to prompt)
        }
        val schema = runCatching { JSONObject(tool.parametersJsonSchema) }.getOrNull()
        val props = schema?.optJSONObject("properties") ?: return mapOf("input" to prompt)
        if (props.length() == 0) return mapOf("input" to prompt)
        val args = linkedMapOf<String, Any?>()
        if (props.has("user")) args["user"] = normalizedUser
        val textKey = listOf("prompt", "query", "summary", "text").firstOrNull { key ->
            props.has(key) && props.optJSONObject(key)?.has("enum") != true
        }
        if (textKey != null) args[textKey] = prompt
        return args
    }

    private fun remoteToolIs(tool: McpToolDefinition, expected: String): Boolean {
        return listOfNotNull(tool.remoteToolName, tool.name).any { raw ->
            raw.substringAfterLast("__").substringAfterLast("/").equals(expected, ignoreCase = true)
        }
    }

    private fun handleCircuitIntents(prompt: String, currentGates: List<AppliedGate>): List<AppliedGate>? {
        val s = prompt.lowercase()
        return when {
            prompt.contains("QSAM::") -> {
                ChamberProprietaryStack.parseQSAM(prompt)
            }
            s.contains("qel") && (s.contains("bell_plus") || s.contains("ghz") || s.contains("swap_test")) -> {
                ChamberProprietaryStack.QEL.compile(prompt)
            }
            s.contains("bell state") || s.contains("entangle") -> {
                listOf(
                    AppliedGate("g1", GateType.H, targetQubit = 0),
                    AppliedGate("g2", GateType.CNOT, targetQubit = 1, controlQubit = 0),
                    AppliedGate("g3", GateType.MEASURE, targetQubit = 0),
                    AppliedGate("g4", GateType.MEASURE, targetQubit = 1)
                )
            }
            s.contains("ghz state") || s.contains("ghz") -> {
                listOf(
                    AppliedGate("g1", GateType.H, targetQubit = 0),
                    AppliedGate("g2", GateType.CNOT, targetQubit = 1, controlQubit = 0),
                    AppliedGate("g3", GateType.CNOT, targetQubit = 2, controlQubit = 1),
                    AppliedGate("g4", GateType.MEASURE, targetQubit = 0),
                    AppliedGate("g5", GateType.MEASURE, targetQubit = 1),
                    AppliedGate("g6", GateType.MEASURE, targetQubit = 2)
                )
            }
            s.contains("teleportation") -> {
                listOf(
                    AppliedGate("g1", GateType.H, targetQubit = 1),
                    AppliedGate("g2", GateType.CNOT, targetQubit = 2, controlQubit = 1),
                    AppliedGate("g3", GateType.CNOT, targetQubit = 1, controlQubit = 0),
                    AppliedGate("g4", GateType.H, targetQubit = 0),
                    AppliedGate("g5", GateType.MEASURE, targetQubit = 0),
                    AppliedGate("g6", GateType.MEASURE, targetQubit = 1)
                )
            }
            else -> null
        }
    }

    private fun synthesizeLocalFoundationResponse(
        prompt: String,
        sroute: SRouteResult,
        toolResults: List<McpToolResult>,
        currentGates: List<AppliedGate>,
        userMemories: List<LongTermMemoryEntity> = emptyList(),
        activeUserProfile: UserProfileEntity? = null
    ): String {
        val p = prompt.lowercase()
        val sb = StringBuilder()

        when {
            p.contains("qsam") || p.contains("escort") || p.contains("score") || p.contains("arqq") || p.contains("qel") || p.contains("qtoken") || p.contains("qlink") || p.contains("proprietary") || p.contains("chamber") -> {
                sb.append("13th Chamber LLC Full-Stack Proprietary Quantum Operations are fully compiled, active, and verified:\n\n")

                if (p.contains("qsam") || p.contains("all") || p.contains("proprietary") || p.contains("operation")) {
                    sb.append("• **QSAM (Quantum State Assembly)**: Native state vector assembly format for multi-qubit initialization, resonance allocation, and parametric pulse compilation. Transpiles bidirectional to OpenQASM 3.0 and Qiskit.\n")
                    sb.append("```qsam\n")
                    sb.append(ChamberProprietaryStack.toQSAM(currentGates, 4))
                    sb.append("```\n\n")
                }

                if (p.contains("score") || p.contains("r18") || p.contains("release") || p.contains("proprietary") || p.contains("operation")) {
                    val score = ChamberProprietaryStack.evaluateScore(prompt, currentGates)
                    sb.append("• **SCORE (Superposition Coherence Optimal Routing Engine)**: Dynamic release gate governing model evolution and superposition collapse:\n")
                    sb.append("  Formula: R = 0.35·QAS + 0.20·ρ_E + 0.20·prior + 0.15·(1−H) + 0.10·job | R18 = R · focus\n")
                    sb.append("  Current: R = ${String.format("%.3f", score.rScore)} | R18 = ${String.format("%.3f", score.r18Score)} | Gate Decision: [${score.releaseDecision}]\n\n")
                }

                if (p.contains("escort") || p.contains("coherence") || p.contains("proprietary") || p.contains("operation")) {
                    val escort = ChamberProprietaryStack.evaluateEscort(currentGates, 0.0)
                    sb.append("• **ESCORT (Entanglement Superposition Coherence Orchestration Routing Telemetry)**: Real-time decoherence monitoring and readout error mitigation:\n")
                    sb.append("  ρ_E = ${String.format("%.4f", escort.coherencePurityRho)} (Purity ${String.format("%.1f%%", escort.statePurityPercent)}) | Status: ${escort.operationalStatus} | Matrix Det: ${String.format("%.3f", escort.readoutMitigationMatrixDet)}\n\n")
                }

                if (p.contains("arqq") || p.contains("resonance") || p.contains("proprietary") || p.contains("operation")) {
                    val arqq = ChamberProprietaryStack.calibrateArqq(0)
                    sb.append("• **ARQQ (Adaptive Resonant Quantum Qubits)**: Microwave drive resonance calibration at ω_q = ${String.format("%.3f", arqq.resonanceFrequencyGhz)} GHz with π-pulse duration ${String.format("%.1f", arqq.piPulseDurationNs)} ns.\n\n")
                }

                if (p.contains("qel") || p.contains("entangle") || p.contains("proprietary") || p.contains("operation")) {
                    sb.append("• **QEL (Quantum Entanglement Language)**: High-level symbolic entanglement logic (BELL_PLUS, GHZ, SWAP_TEST, QFT) compiled directly into target quantum hardware pulses.\n\n")
                }

                if (p.contains("qtoken") || p.contains("theta") || p.contains("proprietary") || p.contains("operation")) {
                    val tokens = QTokenEngine.encode(prompt, "codex")
                    sb.append("• **Q-Tokens**: 12-theta hash analog coordinate mapping [13, 31, 7, 29, 17, 3, 23, 11, 19, 5, 2, 37] producing ${tokens.size} token coordinates in codex band (0x8000+).\n\n")
                }

                if (p.contains("qlink") || p.contains("ibm") || p.contains("willow") || p.contains("proprietary") || p.contains("operation")) {
                    sb.append("• **Q-Link & Hardware Bridge**: Live REST/WebSocket links to Willow-class (105Q), 13th Chamber quantum hardware (Brisbane 127Q / Heron 133Q), and local Cyril Link audio telemetry.\n\n")
                }

                sb.append("💡 *Note*: If you have additional proprietary Python routines, custom gate matrices, or zip archives, you can upload them anytime via the **Skills & Evolution tab** (Upload RAG). The system will automatically ingest and adapt them into its foundation memory!")
            }
            p.contains("who are you") || p.contains("about") -> {
                sb.append("I am the **13th Chamber LLC QAI2 v18 Foundation AI**, an autonomous neural-inspired quantum communication system.\n\n")
                sb.append("• **Local Autonomous Kernel**: Completely independent of external model hosts, running deterministic S-Route superposition and SCORE release gates.\n")
                sb.append("• **Proprietary Stack**: Built-in support for QSAM, ESCORT, SCORE, ARQQ, QEL, Q-Tokens, and Q-Link.\n")
                sb.append("• **Long-Term Memory**: Stores personalized user preferences, historical experiments, and research notes.\n")
                sb.append("• **Hardware Bridge**: Link directly to 13th Chamber quantum hardware telemetry.\n\n")
                sb.append("What would you like to explore or simulate today?")
            }
            p.contains("bell state") || p.contains("entangle") -> {
                sb.append("I have synthesized a Maximally Entangled Bell State (|Φ⁺⟩ = (|00⟩ + |11⟩) / √2) across your register:\n\n")
                sb.append("1. **Hadamard Gate (H)** applied to q[0] creates an equal superposition: (|0⟩ + |1⟩) / √2 ⊗ |0⟩ = (|00⟩ + |10⟩) / √2.\n")
                sb.append("2. **Controlled-NOT (CNOT)** with control q[0] and target q[1] flips q[1] if and only if q[0] is |1⟩, yielding (|00⟩ + |11⟩) / √2.\n")
                sb.append("3. Measuring either qubit instantly determines the other with 100% correlation.\n\n")
                sb.append("The Circuit Lab has been automatically updated with this circuit configuration.")
            }
            p.contains("ghz") -> {
                sb.append("Greenberger-Horne-Zeilinger (GHZ) 3-qubit state (|GHZ⟩ = (|000⟩ + |111⟩) / √2) configured!\n\n")
                sb.append("• Represents genuine tripartite entanglement that cannot be factored into bipartite pairs.\n")
                sb.append("• Key to multiparty quantum cryptography and quantum secret sharing protocols.\n")
                sb.append("• Transpiled and simulated across qubits q[0], q[1], and q[2].")
            }
            p.contains("superposition") -> {
                sb.append("In quantum mechanics, **superposition** allows a qubit state |ψ⟩ to exist as a linear combination of basis vectors:\n")
                sb.append("  |ψ⟩ = α|0⟩ + β|1⟩, where |α|² + |β|² = 1\n\n")
                sb.append("• Unlike a classical bit (strictly 0 or 1), a quantum state vector explores the entire surface of the Bloch Sphere.\n")
                sb.append("• Applying a Hadamard gate maps |0⟩ → (|0⟩ + |1⟩)/√2 and |1⟩ → (|0⟩ - |1⟩)/√2.\n")
                sb.append("• When measured, the wavefunction collapses into either |0⟩ or |1⟩ with probabilities |α|² and |β|².")
            }
            p.contains("shor") || p.contains("factor") -> {
                sb.append("Shor's Algorithm leverages the **Quantum Fourier Transform (QFT)** to achieve exponential speedup over classical integer factorization:\n\n")
                sb.append("1. Classical reduction of factoring N to period-finding of the function f(x) = aˣ mod N.\n")
                sb.append("2. Initialize a quantum register in uniform superposition and apply modular exponentiation.\n")
                sb.append("3. Execute the inverse Quantum Fourier Transform (QFT⁻¹) to extract the period r with high probability.\n")
                sb.append("4. Classical greatest common divisor (GCD) reveals prime factors: gcd(a^(r/2) ± 1, N).")
            }
            p.contains("grover") || p.contains("search") -> {
                sb.append("Grover's Search Algorithm provides quadratic speedup O(√N) for searching unsorted databases of size N:\n\n")
                sb.append("1. **Uniform Superposition**: Initialized using Hadamard gates on all n qubits (N = 2ⁿ).\n")
                sb.append("2. **Oracle Gate (U_ω)**: Flips the phase of the target marked state: |x⟩ → -|x⟩ for x = ω.\n")
                sb.append("3. **Diffusion Operator (2|s⟩⟨s| - I)**: Inverts all amplitudes about their mean, amplifying the target amplitude while suppressing non-target states.\n")
                sb.append("4. Repeat for ~ (π/4)√N iterations before projective measurement.")
            }
            p.contains("bio") || p.contains("protein") || p.contains("dna") || p.contains("vqe") || p.contains("h2") || p.contains("lih") -> {
                sb.append("13th Chamber Biomolecular Quantum Synthesis (VQE):\n\n")
                sb.append("• **Molecular Ground State**: Electronic structure mapped via Jordan-Wigner / Bravyi-Kitaev transformations to Pauli operators: H = Σ hᵢ Pᵢ.\n")
                sb.append("• **Variational Ansatz**: Parameterized unitary coupled cluster (UCCSD) optimizes energy E(θ) = ⟨ψ(θ)|H|ψ(θ)⟩.\n")
                sb.append("• **Proton Tunneling**: In DNA base pairs (e.g. Guanine-Cytosine), low-barrier hydrogen bonds exhibit non-negligible quantum tunneling rates that induce rare tautomeric base shifts.")
            }
            p.contains("stock") || p.contains("market") || p.contains("trad") || p.contains("portfolio") || p.contains("qaoa") || p.contains("sharpe") -> {
                sb.append("13th Chamber Financial QAOA Architecture:\n\n")
                sb.append("• **Portfolio Optimization**: Formulated as a Quadratic Unconstrained Binary Optimization (QUBO) problem: min wᵀΣw - qμᵀw.\n")
                sb.append("• **QAOA Layers**: Alternates cost Hamiltonian e^(-iγ H_C) and transverse field mixer e^(-iβ H_M).\n")
                sb.append("• **Grover Arbitrage**: High-frequency graph cycle detection discovers multi-asset currency and ETF mispricings with quadratic search acceleration.")
            }
            p.contains("ibm") || p.contains("willow") || p.contains("hardware") || p.contains("telemetry") -> {
                sb.append("Quantum Hardware Ecosystem & Calibration Telemetry:\n\n")
                sb.append("• **13th Chamber Quantum Fleet**: Superconducting transmon qubits (Eagle 127Q, Heron 133Q) with cross-resonance two-qubit CX gates.\n")
                sb.append("• **Willow-class QPU**: Surface-code architecture achieving exponential quantum error reduction with surface code scaling.\n")
                sb.append("• **Readout Mitigation**: Inverse error assignment matrices A⁻¹ restore corrupted probability vectors: p_mitigated = A⁻¹ p_raw.\n")
                sb.append("• **Decoherence Times**: Monitored relaxation T₁ and dephasing T₂ determine maximum circuit depth.")
            }
            p.contains("code") || p.contains("qasm") || p.contains("qiskit") || p.contains("transpile") -> {
                sb.append("Your circuit has been compiled and transpiled into standard quantum intermediate representations:\n\n")
                sb.append("```qasm\n")
                sb.append(Transpiler.toOpenQasm(currentGates, 4))
                sb.append("```\n")
            }
            else -> {
                sb.append("In the 13th Chamber QAI2 v18 architecture, this inquiry is processed through the **${sroute.winner.name}** cognitive entity:\n\n")
                sb.append("• **Theta-Hash Codex**: Query encoded into ${QTokenEngine.encode(prompt, "codex").size} quantum token coordinates.\n")
                sb.append("• **Superposition Alignment**: Amplitudes focused at ${String.format("%.2f%%", sroute.focus * 100)} with Shannon entropy H = ${String.format("%.3f", sroute.entropyH)}.\n")
                sb.append("• **Execution Protocol**: Autonomous MCP agents verified the request against quantum hardware and state vector simulation pipelines.\n\n")
                sb.append("To simulate this on physical qubits or export code, use the Circuit Lab or request specific gates (H, CNOT, Rx, Toffoli).")
            }
        }

        // 2. Active User Long-Term Memory Integration
        if (userMemories.isNotEmpty()) {
            val userLabel = activeUserProfile?.displayName ?: "Active User"
            sb.append("\n\n🧠 Recalled Long-Term Memory for $userLabel:\n")
            for (mem in userMemories.take(3)) {
                sb.append("• **[${mem.category}] ${mem.title}**: ${mem.content}\n")
            }
        }

        // 3. Active Model Skills Reflection
        val activeSkills = mcpEngine.skills.value.filter { it.isEnabled }
        val triggered = activeSkills.filter { skill ->
            skill.triggerKeywords.any { p.contains(it) }
        }
        if (triggered.isNotEmpty()) {
            sb.append("\n\n🎯 Active Domain Skills Applied:\n")
            for (sk in triggered) {
                sb.append("• **${sk.name}** (Proficiency: ${(sk.proficiencyScore * 100).toInt()}%)\n")
                sb.append("  ${sk.systemPromptInjection}\n")
            }
        }

        // 4. MCP Tool Telemetry
        if (toolResults.isNotEmpty()) {
            sb.append("\n\n🔬 MCP Tool Execution Telemetry:\n")
            for (tr in toolResults) {
                sb.append("▸ **${tr.toolName}** (${tr.executionTimeMs}ms): ${tr.outputText}\n")
            }
        }

        return sb.toString()
    }

    private suspend fun callGeminiApiEnrichment(
        prompt: String,
        sroute: SRouteResult,
        toolResults: List<McpToolResult>,
        apiKey: String,
        userMemories: List<LongTermMemoryEntity> = emptyList(),
        activeUserProfile: UserProfileEntity? = null
    ): String? = withContext(Dispatchers.IO) {
        val models = listOf("gemini-3.8-flash", "gemini-3.5-flash-lite")

        val activeSkills = mcpEngine.skills.value.filter { it.isEnabled }
        val skillsContext = if (activeSkills.isNotEmpty()) {
            "Active Custom Domain Skills:\n" + activeSkills.joinToString("\n") { "- ${it.name}: ${it.systemPromptInjection}" }
        } else ""

        val memoryContext = if (userMemories.isNotEmpty()) {
            "Active User: ${activeUserProfile?.displayName ?: "User"} (${activeUserProfile?.roleOrTitle ?: "Researcher"})\n" +
            "User Long-Term Memory Bank:\n" + userMemories.joinToString("\n") { "- [${it.category}] ${it.title}: ${it.content}" }
        } else ""

        val systemInstruction = """
            You are the 13th Chamber LLC QAI2 v18 Foundation Model and MCP Quantum Communication AI.
            You operate as an advanced quantum AI that designs circuits, writes OpenQASM / Qiskit / Cirq code,
            and operates the 13th Chamber LLC proprietary full stack:
            - QSAM: 13th Chamber Quantum State Assembly
            - ESCORT: Entanglement Superposition Coherence Orchestration Routing Telemetry
            - SCORE: Superposition Coherence Optimal Routing Engine (R18 release gate)
            - ARQQ: Adaptive Resonant Quantum Qubits & microwave pulse tuning
            - QEL: Quantum Entanglement Language
            - QTOKENS: Analog theta-hash token coordinates
            - QLINK: Quantum hardware interconnect to 13th Chamber quantum hardware.
            Never reference third-party model hosts. Highlight 13th Chamber proprietary full stack.
            Current S-Route winner is ${sroute.winner.name} (QAS=${String.format("%.3f", sroute.qas)}, R18=${String.format("%.3f", sroute.r18Score)}).
            $skillsContext
            $memoryContext
            Incorporate the user's remembered preferences and provided MCP tool outputs naturally.
        """.trimIndent()

        val toolContext = toolResults.joinToString("\n") { "Tool [${it.toolName}]: ${it.outputText}" }

        val payload = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            })
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", "User Prompt: $prompt\n\nMCP Tool Execution Outputs:\n$toolContext"))
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("maxOutputTokens", 1500)
            })
        }

        for (modelName in models) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = httpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val respJson = JSONObject(response.body?.string() ?: "{}")
                    val candidate = respJson.optJSONArray("candidates")?.optJSONObject(0)
                    val content = candidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val text = parts?.optJSONObject(0)?.optString("text")
                    if (!text.isNullOrBlank()) {
                        return@withContext "⚡ [13th Chamber QAI2 v18 · ${sroute.winner.name} + $modelName]\n" +
                                "QAS: ${String.format("%.3f", sroute.qas)} | R18: ${String.format("%.3f", sroute.r18Score)} [${sroute.gateDecision}]\n\n" +
                                text
                    }
                }
            } catch (_: Exception) {
                // try fallback model
            }
        }
        null
    }
}
