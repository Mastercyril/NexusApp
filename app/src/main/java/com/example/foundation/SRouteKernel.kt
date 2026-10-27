package com.example.foundation

import com.example.quantum.QTokenEngine
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * 13th Chamber Cognitive Entities in Superposition.
 */
enum class ChamberEntity(val entityName: String, val role: String, val primaryDomain: String) {
    NEXUS("NEXUS", "Quantum QPU Orchestrator", "Hardware bridges, IBM/Willow, Qubits, SCORE/ESCORT"),
    ORACLE("ORACLE", "Semantic & Consciousness Core", "Ethics, meaning, quantum soul, ontology"),
    GENESIS("GENESIS", "Adaptive Learning & Synthesis", "Circuit design, UI telemetry, Modelife clocks"),
    CODEX("CODEX", "Bytecode & Token Compiler", "Theta Q-Tokens, OpenQASM, Qiskit transpilation"),
    XOALPHA("XOALPHA", "Autonomous MCP Agent", "MCP protocol dispatch, debugging, execution loops"),
    OPUS("OPUS", "Quantum Applied Science", "Financial QAOA, Protein VQE, Biology, Patent strategy")
}

/**
 * S-Route Evaluation Result.
 */
data class SRouteResult(
    val version: String,
    val winner: ChamberEntity,
    val pWin: Double,
    val probabilities: Map<ChamberEntity, Double>,
    val qas: Double,
    val entropyH: Double,
    val focus: Double,
    val rScore: Double,
    val r18Score: Double,
    val gateDecision: String
)

/**
 * SRouteKernel implements the 13th Chamber QAI2 v18 Superposition Route.
 * Routes user queries across cognitive amplitudes and computes the R18 release gate.
 */
object SRouteKernel {
    private val ENTITIES = ChamberEntity.values()

    private val LEXICON = mapOf(
        ChamberEntity.NEXUS to listOf("quantum", "ibm", "qubit", "score", "escort", "willow", "hardware", "telemetry"),
        ChamberEntity.ORACLE to listOf("meaning", "why", "ethic", "soul", "consciousness", "philosophy", "origin"),
        ChamberEntity.GENESIS to listOf("learn", "teach", "gui", "modelife", "circuit", "build", "design", "gate"),
        ChamberEntity.CODEX to listOf("theta", "codex", "encode", "qasm", "q-token", "transpile", "python", "qiskit"),
        ChamberEntity.XOALPHA to listOf("xo alpha", "agent", "debug", "mcp", "protocol", "loop", "tool", "dispatch"),
        ChamberEntity.OPUS to listOf("analyze", "patent", "strategy", "stock", "market", "biology", "protein", "vqe", "finance")
    )

    fun route(text: String, temperature: Double = 2.4): SRouteResult {
        val s = text.lowercase()
        val cues = mutableMapOf<ChamberEntity, Double>()
        for (e in ENTITIES) {
            cues[e] = 1.0
        }

        for ((entity, words) in LEXICON) {
            val matches = words.count { s.contains(it) }
            cues[entity] = (cues[entity] ?: 1.0) + (0.35 * matches)
        }

        // Softmax with temperature lambda
        val maxVal = cues.values.maxOrNull() ?: 1.0
        val expMap = cues.mapValues { exp(temperature * (it.value - maxVal)) }
        val sumExp = expMap.values.sum().coerceAtLeast(1e-9)
        val probs = expMap.mapValues { it.value / sumExp }

        // Shannon entropy H
        var h = 0.0
        for (p in probs.values) {
            if (p > 1e-12) {
                h -= p * ln(p)
            }
        }

        val maxEntropy = ln(ENTITIES.size.toDouble())
        val focus = (1.0 - (h / maxEntropy)).coerceIn(0.0, 1.0)

        // Q-Token computation
        val tokens = QTokenEngine.encode(text, mode = "codex")
        val qas = QTokenEngine.computeQAS(tokens)

        // SCORE / ESCORT release equation: R = 0.35 QAS + 0.20 rho_E + 0.20 prior + 0.15(1-H/2) + 0.10 job
        val rhoE = 0.40
        val prior = 0.80
        val jobStatus = 0.85
        val normH = min(1.0, h / 2.0)
        val r = 0.35 * qas + 0.20 * rhoE + 0.20 * prior + 0.15 * (1.0 - normH) + 0.10 * jobStatus

        // R18 incorporates superposition focus factor
        val r18 = max(0.0, min(1.0, r * (1.0 + 0.04 * focus)))

        val sorted = probs.entries.sortedByDescending { it.value }
        val winner = sorted.first().key
        val pWin = sorted.first().value
        val gate = if (r18 >= 0.85) "PASS" else if (r18 >= 0.78) "ESCORT" else "CALIBRATE"

        return SRouteResult(
            version = "18.0.0-QAI2",
            winner = winner,
            pWin = pWin,
            probabilities = probs,
            qas = qas,
            entropyH = h,
            focus = focus,
            rScore = r,
            r18Score = r18,
            gateDecision = gate
        )
    }
}
