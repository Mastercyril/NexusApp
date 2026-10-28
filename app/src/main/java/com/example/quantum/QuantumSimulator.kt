package com.example.quantum

import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Complex number for quantum state amplitude calculations.
 */
data class Complex(val re: Double, val im: Double) {
    operator fun plus(other: Complex) = Complex(re + other.re, im + other.im)
    operator fun minus(other: Complex) = Complex(re - other.re, im - other.im)
    operator fun times(other: Complex) = Complex(re * other.re - im * other.im, re * other.im + im * other.re)
    operator fun times(scalar: Double) = Complex(re * scalar, im * scalar)

    fun magnitudeSquared(): Double = re * re + im * im
    fun magnitude(): Double = sqrt(magnitudeSquared())
    fun phase(): Double = atan2(im, re)

    override fun toString(): String {
        return when {
            im == 0.0 -> String.format("%.3f", re)
            re == 0.0 -> String.format("%.3fi", im)
            im > 0 -> String.format("%.3f + %.3fi", re, im)
            else -> String.format("%.3f - %.3fi", re, -im)
        }
    }

    companion object {
        val ZERO = Complex(0.0, 0.0)
        val ONE = Complex(1.0, 0.0)
        val I = Complex(0.0, 1.0)
        val INV_SQRT2 = Complex(1.0 / sqrt(2.0), 0.0)
    }
}

/**
 * Quantum Gate definitions.
 */
enum class GateType(val symbol: String, val displayName: String, val targetQubits: Int) {
    H("H", "Hadamard", 1),
    X("X", "Pauli-X (NOT)", 1),
    Y("Y", "Pauli-Y", 1),
    Z("Z", "Pauli-Z", 1),
    S("S", "Phase (S)", 1),
    T("T", "π/8 (T)", 1),
    RX("Rx", "Rx(θ)", 1),
    RY("Ry", "Ry(θ)", 1),
    RZ("Rz", "Rz(θ)", 1),
    CNOT("CX", "Controlled-NOT", 2),
    CZ("CZ", "Controlled-Z", 2),
    SWAP("SW", "Swap", 2),
    TOFFOLI("CCX", "Toffoli (CCX)", 3),
    MEASURE("M", "Measurement", 1)
}

/**
 * Individual Gate application in a quantum circuit.
 */
data class AppliedGate(
    val id: String,
    val type: GateType,
    val targetQubit: Int,
    val controlQubit: Int? = null,
    val controlQubit2: Int? = null,
    val angleTheta: Double = Math.PI / 2.0
)

/**
 * Single Qubit Bloch Sphere coordinates.
 */
data class BlochCoordinates(
    val qubit: Int,
    val theta: Double, // polar angle in radians [0, pi]
    val phi: Double,   // azimuthal angle in radians [0, 2pi]
    val prob0: Double,
    val prob1: Double
)

/**
 * Result of quantum circuit simulation.
 */
data class SimulationResult(
    val numQubits: Int,
    val stateVector: List<Complex>,
    val probabilities: List<Double>,
    val measurementCounts: Map<String, Int>,
    val blochCoordinates: List<BlochCoordinates>,
    val totalExecutionTimeMs: Long,
    val circuitDepth: Int,
    val fidelity: Double
)

/**
 * Standalone Quantum Circuit Simulator.
 * Simulates up to 5 qubits (32-dimensional complex Hilbert space).
 */
class QuantumSimulator(val numQubits: Int = 4) {

    fun runCircuit(gates: List<AppliedGate>, shots: Int = 1024, noiseDamping: Double = 0.0): SimulationResult {
        val startTime = System.currentTimeMillis()
        val effectiveQubits = maxOf(
            numQubits,
            gates.maxOfOrNull { maxOf(it.targetQubit, it.controlQubit ?: 0, it.controlQubit2 ?: 0) + 1 } ?: numQubits
        ).coerceIn(2, 8)
        val dim = 1 shl effectiveQubits

        // Initialize state vector |000...0> = 1.0, all other amplitudes = 0.0
        var state = Array(dim) { Complex.ZERO }
        state[0] = Complex.ONE

        // Apply gates sequentially
        for (gate in gates) {
            state = applyGate(state, gate, effectiveQubits, dim)
        }

        // Apply optional noise / decoherence damping
        if (noiseDamping > 0.0) {
            val damp = (1.0 - (noiseDamping * 0.15)).coerceIn(0.5, 1.0)
            state = Array(dim) { i ->
                if (i == 0) state[i] * (1.0 / damp) else state[i] * damp
            }
        }

        // Normalize state vector
        var normSq = 0.0
        for (c in state) normSq += c.magnitudeSquared()
        val norm = if (normSq > 1e-12) sqrt(normSq) else 1.0
        val normalizedState = state.map { Complex(it.re / norm, it.im / norm) }

        // Compute basis probabilities
        val probabilities = normalizedState.map { it.magnitudeSquared().coerceIn(0.0, 1.0) }

        // Perform Monte-Carlo projective measurements
        val measurementCounts = mutableMapOf<String, Int>()
        for (s in 0 until shots) {
            val r = Math.random()
            var cumulative = 0.0
            var sampledIndex = 0
            for (idx in probabilities.indices) {
                cumulative += probabilities[idx]
                if (r <= cumulative) {
                    sampledIndex = idx
                    break
                }
            }
            val bitstring = sampledIndex.toString(2).padStart(effectiveQubits, '0')
            measurementCounts[bitstring] = (measurementCounts[bitstring] ?: 0) + 1
        }

        // Compute per-qubit reduced Bloch coordinates
        val blochCoords = (0 until effectiveQubits).map { q ->
            computeBlochSphere(normalizedState, q, effectiveQubits, dim)
        }

        val elapsed = System.currentTimeMillis() - startTime
        val fidelity = 0.998 - (gates.size * 0.0012) - (noiseDamping * 0.08)

        return SimulationResult(
            numQubits = effectiveQubits,
            stateVector = normalizedState,
            probabilities = probabilities,
            measurementCounts = measurementCounts,
            blochCoordinates = blochCoords,
            totalExecutionTimeMs = elapsed,
            circuitDepth = gates.size,
            fidelity = fidelity.coerceIn(0.72, 0.999)
        )
    }

    private fun applyGate(state: Array<Complex>, gate: AppliedGate, effectiveQubits: Int, dim: Int): Array<Complex> {
        val next = state.copyOf()
        val target = gate.targetQubit
        if (target >= effectiveQubits) return next
        val targetMask = 1 shl (effectiveQubits - 1 - target)

        when (gate.type) {
            GateType.H -> {
                val inv2 = 1.0 / sqrt(2.0)
                for (i in 0 until dim) {
                    if ((i and targetMask) == 0) {
                        val j = i or targetMask
                        val a = state[i]
                        val b = state[j]
                        next[i] = Complex((a.re + b.re) * inv2, (a.im + b.im) * inv2)
                        next[j] = Complex((a.re - b.re) * inv2, (a.im - b.im) * inv2)
                    }
                }
            }
            GateType.X -> {
                for (i in 0 until dim) {
                    if ((i and targetMask) == 0) {
                        val j = i or targetMask
                        next[i] = state[j]
                        next[j] = state[i]
                    }
                }
            }
            GateType.Y -> {
                for (i in 0 until dim) {
                    if ((i and targetMask) == 0) {
                        val j = i or targetMask
                        // Y = [0 -i; i 0]
                        next[i] = Complex(state[j].im, -state[j].re)
                        next[j] = Complex(-state[i].im, state[i].re)
                    }
                }
            }
            GateType.Z -> {
                for (i in 0 until dim) {
                    if ((i and targetMask) != 0) {
                        next[i] = Complex(-state[i].re, -state[i].im)
                    }
                }
            }
            GateType.S -> {
                for (i in 0 until dim) {
                    if ((i and targetMask) != 0) {
                        // S = [1 0; 0 i] -> multiply by i
                        next[i] = Complex(-state[i].im, state[i].re)
                    }
                }
            }
            GateType.T -> {
                val cos45 = cos(Math.PI / 4.0)
                val sin45 = sin(Math.PI / 4.0)
                for (i in 0 until dim) {
                    if ((i and targetMask) != 0) {
                        // e^(i pi/4) = cos(pi/4) + i sin(pi/4)
                        val a = state[i]
                        next[i] = Complex(a.re * cos45 - a.im * sin45, a.re * sin45 + a.im * cos45)
                    }
                }
            }
            GateType.RX -> {
                val half = gate.angleTheta / 2.0
                val c = cos(half)
                val s = sin(half)
                for (i in 0 until dim) {
                    if ((i and targetMask) == 0) {
                        val j = i or targetMask
                        val a = state[i]
                        val b = state[j]
                        // Rx(θ) = [cos(θ/2), -i sin(θ/2); -i sin(θ/2), cos(θ/2)]
                        next[i] = Complex(a.re * c + b.im * s, a.im * c - b.re * s)
                        next[j] = Complex(b.re * c + a.im * s, b.im * c - a.re * s)
                    }
                }
            }
            GateType.RY -> {
                val half = gate.angleTheta / 2.0
                val c = cos(half)
                val s = sin(half)
                for (i in 0 until dim) {
                    if ((i and targetMask) == 0) {
                        val j = i or targetMask
                        val a = state[i]
                        val b = state[j]
                        next[i] = Complex(a.re * c - b.re * s, a.im * c - b.im * s)
                        next[j] = Complex(a.re * s + b.re * c, a.im * s + b.im * c)
                    }
                }
            }
            GateType.RZ -> {
                val half = gate.angleTheta / 2.0
                val c = cos(half)
                val s = sin(half)
                for (i in 0 until dim) {
                    val a = state[i]
                    if ((i and targetMask) == 0) {
                        // e^(-i θ/2)
                        next[i] = Complex(a.re * c + a.im * s, a.im * c - a.re * s)
                    } else {
                        // e^(i θ/2)
                        next[i] = Complex(a.re * c - a.im * s, a.im * c + a.re * s)
                    }
                }
            }
            GateType.CNOT -> {
                val control = gate.controlQubit ?: return next
                if (control >= effectiveQubits) return next
                val ctrlMask = 1 shl (effectiveQubits - 1 - control)
                for (i in 0 until dim) {
                    if ((i and ctrlMask) != 0 && (i and targetMask) == 0) {
                        val j = i or targetMask
                        next[i] = state[j]
                        next[j] = state[i]
                    }
                }
            }
            GateType.CZ -> {
                val control = gate.controlQubit ?: return next
                if (control >= effectiveQubits) return next
                val ctrlMask = 1 shl (effectiveQubits - 1 - control)
                for (i in 0 until dim) {
                    if ((i and ctrlMask) != 0 && (i and targetMask) != 0) {
                        next[i] = Complex(-state[i].re, -state[i].im)
                    }
                }
            }
            GateType.SWAP -> {
                val q2 = gate.controlQubit ?: return next
                if (q2 >= effectiveQubits) return next
                val m2 = 1 shl (effectiveQubits - 1 - q2)
                for (i in 0 until dim) {
                    val b1 = (i and targetMask) != 0
                    val b2 = (i and m2) != 0
                    if (b1 != b2 && b1) {
                        val j = (i and targetMask.inv()) or m2
                        next[i] = state[j]
                        next[j] = state[i]
                    }
                }
            }
            GateType.TOFFOLI -> {
                val c1 = gate.controlQubit ?: return next
                val c2 = gate.controlQubit2 ?: return next
                if (c1 >= effectiveQubits || c2 >= effectiveQubits) return next
                val m1 = 1 shl (effectiveQubits - 1 - c1)
                val m2 = 1 shl (effectiveQubits - 1 - c2)
                for (i in 0 until dim) {
                    if ((i and m1) != 0 && (i and m2) != 0 && (i and targetMask) == 0) {
                        val j = i or targetMask
                        next[i] = state[j]
                        next[j] = state[i]
                    }
                }
            }
            GateType.MEASURE -> {
                // Identity for state vector evolution in pure circuit simulation
            }
        }
        return next
    }

    private fun computeBlochSphere(state: List<Complex>, targetQubit: Int, effectiveQubits: Int, dim: Int): BlochCoordinates {
        val targetMask = 1 shl (effectiveQubits - 1 - targetQubit)
        var p0 = 0.0
        var p1 = 0.0
        var offDiag = Complex.ZERO

        for (i in 0 until dim) {
            val magSq = state[i].magnitudeSquared()
            if ((i and targetMask) == 0) {
                p0 += magSq
                val j = i or targetMask
                // off-diagonal rho_01 = c_i * c_j^*
                val a = state[i]
                val b = state[j]
                val conj = Complex(a.re * b.re + a.im * b.im, a.im * b.re - a.re * b.im)
                offDiag = offDiag + conj
            } else {
                p1 += magSq
            }
        }

        val theta = 2.0 * acos(sqrt(p0.coerceIn(0.0, 1.0)))
        val phi = offDiag.phase()
        val normalizedPhi = if (phi < 0) phi + 2 * Math.PI else phi

        return BlochCoordinates(
            qubit = targetQubit,
            theta = theta,
            phi = normalizedPhi,
            prob0 = p0.coerceIn(0.0, 1.0),
            prob1 = p1.coerceIn(0.0, 1.0)
        )
    }
}
