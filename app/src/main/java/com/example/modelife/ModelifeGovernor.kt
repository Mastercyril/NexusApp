package com.example.modelife

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Modelife cellular cycle phases.
 */
enum class CellPhase(val label: String, val description: String) {
    G1("G1 (Growth)", "Subsystem initial state & register alignment"),
    S("S (Synthesis)", "Superposition state vector synthesis & gate expansion"),
    G2("G2 (Mitotic Prep)", "Readout error calibration & dynamic decoupling"),
    M("M (Mitosis)", "Decoherence collapse & projective measurement"),
    QUANTUM("Q (Quantum)", "Macroscopic entangled resonance across qubits")
}

data class ModelifeState(
    val bpm: Int = 64,
    val cellPhase: CellPhase = CellPhase.G1,
    val coherence: Double = 0.700,
    val qas: Double = 0.908,
    val uptimeSeconds: Long = 0,
    val episodes: List<ModelifeEpisode> = emptyList()
)

data class ModelifeEpisode(
    val timestamp: String,
    val phase: String,
    val bpm: Int,
    val coherence: Double,
    val message: String
)

/**
 * ModelifeGovernor manages the internal heartbeat clock, cell phase transitions,
 * and quantum coherence governor.
 */
class ModelifeGovernor(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
    private val _state = MutableStateFlow(ModelifeState())
    val state: StateFlow<ModelifeState> = _state.asStateFlow()

    private var clockJob: Job? = null
    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    init {
        startHeartbeat()
    }

    fun startHeartbeat() {
        clockJob?.cancel()
        clockJob = scope.launch {
            var tick = 0L
            val phases = CellPhase.values()
            while (isActive) {
                delay(1000)
                tick++
                val curr = _state.value
                val phaseIdx = ((tick / 8) % phases.size).toInt()
                val nextPhase = phases[phaseIdx]

                // Coherence oscillates gently with quantum resonance
                val baseCoh = 0.72 + 0.18 * Math.sin(tick * 0.15)
                val clampedCoh = baseCoh.coerceIn(0.55, 0.96)

                // Heartbeat BPM fluctuates naturally between 62 and 84
                val nextBpm = 64 + (Math.sin(tick * 0.2) * 12).toInt()

                val newEpisode = if (tick % 15 == 0L) {
                    ModelifeEpisode(
                        timestamp = dateFormat.format(Date()),
                        phase = nextPhase.label,
                        bpm = nextBpm,
                        coherence = clampedCoh,
                        message = "Episode #${tick / 15}: Coherence lock achieved in ${nextPhase.label}"
                    )
                } else null

                val epList = if (newEpisode != null) {
                    (curr.episodes + newEpisode).takeLast(25)
                } else curr.episodes

                _state.value = curr.copy(
                    bpm = nextBpm,
                    cellPhase = nextPhase,
                    coherence = clampedCoh,
                    uptimeSeconds = tick,
                    episodes = epList
                )
            }
        }
    }

    fun recordManualEpisode(tag: String, detail: String) {
        val curr = _state.value
        val ep = ModelifeEpisode(
            timestamp = dateFormat.format(Date()),
            phase = curr.cellPhase.label,
            bpm = curr.bpm,
            coherence = curr.coherence,
            message = "[$tag] $detail"
        )
        _state.value = curr.copy(episodes = (curr.episodes + ep).takeLast(25))
    }

    fun updateQas(newQas: Double) {
        _state.value = _state.value.copy(qas = newQas)
    }
}
