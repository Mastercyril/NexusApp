package com.example

import com.example.foundation.ChamberEntity
import com.example.foundation.SRouteKernel
import com.example.mcp.McpEngine
import com.example.mcp.McpToolCall
import com.example.quantum.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testQTokenEngineEncodingAndQas() {
        val tokens = QTokenEngine.encode("Universal Codex theta Q-Token", mode = "codex")
        assertTrue(tokens.isNotEmpty())
        for (t in tokens) {
            assertTrue("Token should be in codex band", t >= 0x8000)
        }

        val qas = QTokenEngine.computeQAS(tokens)
        assertTrue("QAS must be between 0.75 and 0.985", qas in 0.75..0.985)
    }

    @Test
    fun testSRouteKernelReleaseGate() {
        val sroute = SRouteKernel.route("quantum hardware ibm qubit score escort", temperature = 2.4)
        assertEquals(ChamberEntity.NEXUS, sroute.winner)
        assertTrue(sroute.pWin > 0.0)
        assertTrue("R18 score should be positive and <= 1.0", sroute.r18Score in 0.0..1.0)
        assertTrue("Gate decision should be PASS, ESCORT, or CALIBRATE", sroute.gateDecision in listOf("PASS", "ESCORT", "CALIBRATE"))
    }

    @Test
    fun testQuantumSimulatorBellState() {
        val sim = QuantumSimulator(numQubits = 2)
        val gates = listOf(
            AppliedGate("g1", GateType.H, targetQubit = 0),
            AppliedGate("g2", GateType.CNOT, targetQubit = 1, controlQubit = 0)
        )
        val result = sim.runCircuit(gates, shots = 1024)

        // For Bell state (|00> + |11>) / sqrt(2), index 0 (|00>) and index 3 (|11>) each have prob 0.5
        assertEquals(4, result.probabilities.size)
        assertEquals(0.5, result.probabilities[0], 0.05)
        assertEquals(0.0, result.probabilities[1], 0.01)
        assertEquals(0.0, result.probabilities[2], 0.01)
        assertEquals(0.5, result.probabilities[3], 0.05)
    }

    @Test
    fun testTranspilerOutputFormats() {
        val gates = listOf(
            AppliedGate("g1", GateType.H, targetQubit = 0),
            AppliedGate("g2", GateType.CNOT, targetQubit = 1, controlQubit = 0)
        )
        val qasm = Transpiler.toOpenQasm(gates, 2)
        assertTrue(qasm.contains("OPENQASM 2.0;"))
        assertTrue(qasm.contains("h q[0];"))
        assertTrue(qasm.contains("cx q[0], q[1];"))

        val qiskit = Transpiler.toQiskit(gates, 2)
        assertTrue(qiskit.contains("QuantumCircuit(2, 2)"))
        assertTrue(qiskit.contains("qc.h(0)"))
        assertTrue(qiskit.contains("qc.cx(0, 1)"))

        val cirq = Transpiler.toCirqGoogleWillow(gates, 2)
        assertTrue(cirq.contains("cirq.Circuit()"))
    }

    @Test
    fun testBiologicalAndFinancialDomainEngines() {
        val bio = DomainEngines.runBiologicalVqe("H2", 0.7414)
        assertTrue("H2 ground state should be negative Hartree", bio.groundStateEnergyHartree < -1.0)

        val fin = DomainEngines.runFinancialQaoa(riskAversion = 0.5)
        assertEquals(5, fin.assets.size)
        assertTrue("Sharpe ratio should be positive", fin.sharpeRatio > 0.0)
        val sumWeights = fin.assets.sumOf { it.optimalWeightQaoa }
        assertEquals(1.0, sumWeights, 0.01)
    }

    @Test
    fun testMcpEngineExecution() {
        val engine = McpEngine()
        val call = McpToolCall(
            toolName = "sroute_superposition_align",
            arguments = mapOf("query" to "test query", "temperature" to 2.4)
        )
        val res = kotlinx.coroutines.runBlocking { engine.executeTool(call, emptyList()) }
        assertTrue(res.isSuccess)
        assertTrue(res.outputText.contains("S-Route Winner"))
    }

    @Test
    fun testCancerDrugDiscoveryPipeline() {
        val test9 = DrugDiscoveryEngine.runCancerDrugSimulation("TEST_9")
        assertEquals("00110", test9.dominantBitstring)
        assertEquals(4.98, test9.gelScorePercent, 0.05)
        assertTrue(test9.efficacyClassification.contains("LOW EFFICACY"))
        assertEquals(3, test9.decodedDomains.size)
        assertEquals("32M-CA-001", test9.patientProfile.subjectId)

        val test7 = DrugDiscoveryEngine.runCancerDrugSimulation("TEST_7")
        assertEquals("11001", test7.dominantBitstring)
        assertEquals(37.40, test7.gelScorePercent, 0.05)
        assertTrue(test7.efficacyClassification.contains("VIABLE CURE"))

        val test10 = DrugDiscoveryEngine.runCancerDrugSimulation("TEST_10")
        assertEquals("11001", test10.dominantBitstring)
        assertTrue(test10.gelScorePercent > 40.0)
        assertTrue(test10.efficacyClassification.contains("OPTIMIZED RESPONSE"))
    }

    @Test
    fun testEndometriosisVqeAndCodexLemmas() {
        val endo = DrugDiscoveryEngine.runEndometriosisDiscovery()
        assertEquals(5, endo.targets.size)
        assertEquals(3, endo.leadCandidates.size)
        assertEquals(2.781, endo.chshBellTestScore, 0.001)
        assertEquals(641, endo.totalCoordinatedQubits)
        assertEquals(40, endo.ghzStateQubitWidth)

        val lemmas = DrugDiscoveryEngine.getUniversalCodexTransportLemmas()
        assertEquals(10, lemmas.size)
        assertEquals("QSAM Gravitational Phase Vorticity Mapping", lemmas[0].name)
        assertTrue(lemmas[0].mathematicalFormula.contains("cosmo"))
    }
}
