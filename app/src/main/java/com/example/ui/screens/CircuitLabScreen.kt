package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quantum.AppliedGate
import com.example.quantum.ChamberProprietaryStack
import com.example.quantum.GateType
import com.example.quantum.Transpiler
import com.example.ui.MainViewModel
import com.example.ui.components.BlochSphereCanvas
import com.example.ui.components.StateVectorBars
import com.example.ui.theme.*

/**
 * CircuitLabScreen: 4-Qubit Quantum Circuit builder, Gate palette,
 * State Vector simulation, Bloch spheres, and Transpilation.
 */
@Composable
fun CircuitLabScreen(viewModel: MainViewModel) {
    val appliedGates by viewModel.appliedGates.collectAsState()
    val simulationResult by viewModel.simulationResult.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var selectedTargetQubit by remember { mutableStateOf(0) }
    var selectedControlQubit by remember { mutableStateOf(1) }
    var transpilerTab by remember { mutableStateOf(0) } // 0: QASM, 1: Qiskit, 2: Cirq, 3: Q-Token

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Circuit Header & Presets
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("circuit_controls_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QUANTUM CIRCUIT LAB",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = { viewModel.clearCircuit() },
                                modifier = Modifier.size(32.dp).testTag("btn_clear_circuit")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Clear", tint = TextMuted)
                            }
                            IconButton(
                                onClick = { viewModel.runSimulation() },
                                modifier = Modifier.size(32.dp).testTag("btn_run_sim")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = QuantumCyan)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "13TH CHAMBER PROPRIETARY PRESETS",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = QuantumIndigo
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            listOf(
                                "cancer_test9" to "🧬 Cancer Test 9 (5Q Torino d5olgt)",
                                "cancer_test10" to "💉 Cancer Test 10 (Targeted Triple)",
                                "cancer_test7" to "🧠 Cancer Test 7 GBM (37.4% GEL)",
                                "endo_hsd17b1" to "🧪 Endo HSD17B1 VQE (16Q)",
                                "endo_ghz" to "🔬 Endo 40Q GHZ Network",
                                "codex_phase5" to "Universal Codex Phase 5 (8Q)",
                                "torino_348x" to "Torino 348x Error Suppression (Job d5087)",
                                "torino_481x" to "Torino 481x Speedup (Job d529j)",
                                "aspirin" to "Aspirin-COX2 Binding (Job d529r)",
                                "benzene" to "Benzene C6H6 π-Rings (5Q)",
                                "qels_multi" to "QELS Multi-Equation Link (6Q)",
                                "linked_qsam" to "Linked QSAM Bell-CHSH",
                                "simon_dcp" to "Simon DCP Pi-Codex (6Q)",
                                "miner_planner" to "F2Pool Quantum Miner Planner",
                                "loop_emulator" to "Fermi-4 Loop Emulator (Knot+Bus)",
                                "bell" to "Bell State (|Φ+⟩)",
                                "ghz" to "GHZ (3-Qubit)",
                                "qft" to "Quantum Fourier",
                                "superposition" to "Uniform Superposition"
                            )
                        ) { (key, label) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChipBackground)
                                    .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setPresetCircuit(key) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("preset_$key")
                            ) {
                                Text(label, fontSize = 11.sp, color = if (key.startsWith("torino") || key.startsWith("codex")) QuantumCyan else TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Pi-Codex 1–9 Quantum Binary & Angle Generator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("picodex_1to9_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                var selectedDigit by remember { mutableStateOf(1) }
                val weight = remember(selectedDigit) { ChamberProprietaryStack.digitWeight(selectedDigit) }
                val bits = remember(selectedDigit) { ChamberProprietaryStack.digitToBits(selectedDigit) }
                val angles = remember(selectedDigit) { ChamberProprietaryStack.codexAnglesForDigit(selectedDigit) }

                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PI-CODEX 1–9 → QUANTUM BINARY",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                        Text(
                            text = "π·φ = ${String.format("%.4f", ChamberProprietaryStack.PI_CODEX)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = QuantumIndigo
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Select Codex Digit (1..9):", fontSize = 10.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        (1..9).forEach { d ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selectedDigit == d) QuantumCyan else ChipBackground)
                                    .border(1.dp, if (selectedDigit == d) QuantumCyan else PanelBorder, RoundedCornerShape(6.dp))
                                    .clickable { selectedDigit = d },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$d",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedDigit == d) SpaceBlack else TextPrimary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChipBackground)
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Digit $selectedDigit Binary: |$bits⟩", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                                Text("Codex Weight: ${String.format("%.6f", weight)}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = TextMuted)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "θ angles: [${angles.joinToString(", ") { String.format("%.4f", it) }}] rad",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val gates = ChamberProprietaryStack.buildPiCodexDigitCircuit(listOf(selectedDigit))
                            gates.forEach { viewModel.addGate(it) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = QuantumIndigo),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_load_picodex_digit")
                    ) {
                        Text("Inject Digit $selectedDigit QSAM Circuit (4 Wires)", fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Applied Gates on Qubit Wires
        item {
            val totalWires = maxOf(4, (simulationResult?.numQubits ?: 4), (appliedGates.maxOfOrNull { maxOf(it.targetQubit, it.controlQubit ?: 0, it.controlQubit2 ?: 0) + 1 } ?: 4)).coerceIn(4, 8)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "REGISTER WIRES ($totalWires QUBITS)",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    (0 until totalWires).forEach { qubitIdx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "q[$qubitIdx]",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuantumIndigo,
                                modifier = Modifier.width(42.dp)
                            )

                            // Wire line and gates on this qubit
                            LazyRow(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ChipBackground)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val qubitGates = appliedGates.filter {
                                    it.targetQubit == qubitIdx || it.controlQubit == qubitIdx || it.controlQubit2 == qubitIdx
                                }

                                if (qubitGates.isEmpty()) {
                                    item {
                                        Text("— — — — — (identity) — — — — —", fontSize = 10.sp, color = TextDim, fontFamily = FontFamily.Monospace)
                                    }
                                } else {
                                    items(qubitGates) { gate ->
                                        GateChip(gate = gate, onRemove = { viewModel.removeGate(gate.id) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Gate Insertion Palette
        item {
            val totalWires = maxOf(4, (simulationResult?.numQubits ?: 4), (appliedGates.maxOfOrNull { maxOf(it.targetQubit, it.controlQubit ?: 0, it.controlQubit2 ?: 0) + 1 } ?: 4)).coerceIn(4, 8)

            Card(
                modifier = Modifier.fillMaxWidth().testTag("gate_palette_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "INSERT QUANTUM GATE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuantumIndigo
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Target Qubit:", fontSize = 11.sp, color = TextMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (0 until totalWires).forEach { q ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (selectedTargetQubit == q) QuantumCyan else ChipBackground)
                                            .clickable { selectedTargetQubit = q },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$q", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTargetQubit == q) SpaceBlack else TextPrimary)
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Control Qubit:", fontSize = 11.sp, color = TextMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (0 until totalWires).forEach { q ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (selectedControlQubit == q) QuantumViolet else ChipBackground)
                                            .clickable { selectedControlQubit = q },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$q", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedControlQubit == q) SpaceBlack else TextPrimary)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Single Qubit Gates:", fontSize = 10.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(GateType.H, GateType.X, GateType.Y, GateType.Z, GateType.S, GateType.T, GateType.RX, GateType.RY, GateType.RZ, GateType.MEASURE)) { gt ->
                            Button(
                                onClick = {
                                    viewModel.addGate(
                                        AppliedGate(
                                            id = "g_${System.currentTimeMillis()}_${gt.symbol}",
                                            type = gt,
                                            targetQubit = selectedTargetQubit
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("gate_btn_${gt.symbol}")
                            ) {
                                Text(gt.symbol, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = QuantumCyan)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Multi Qubit Gates (Control → Target):", fontSize = 10.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(GateType.CNOT, GateType.CZ, GateType.SWAP, GateType.TOFFOLI).forEach { gt ->
                            Button(
                                onClick = {
                                    viewModel.addGate(
                                        AppliedGate(
                                            id = "g_${System.currentTimeMillis()}_${gt.symbol}",
                                            type = gt,
                                            targetQubit = selectedTargetQubit,
                                            controlQubit = selectedControlQubit,
                                            controlQubit2 = if (gt == GateType.TOFFOLI) (selectedControlQubit + 1) % 4 else null
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("gate_btn_${gt.symbol}")
                            ) {
                                Text(gt.symbol, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = QuantumViolet)
                            }
                        }
                    }
                }
            }
        }

        // State Vector Simulation & Hilbert Probabilities
        item {
            simulationResult?.let { res ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("state_vector_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "STATE VECTOR PROBABILITIES (|ψ⟩)",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuantumCyan
                            )
                            Text(
                                text = "Fidelity: ${String.format("%.3f", res.fidelity)}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = QuantumIndigo
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        StateVectorBars(stateVector = res.stateVector, numQubits = 4)
                    }
                }
            }
        }

        // 3D Bloch Spheres for Each Qubit
        item {
            simulationResult?.let { res ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("bloch_spheres_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "BLOCH SPHERES (REDUCED STATES)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumViolet
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            res.blochCoordinates.forEach { bc ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    BlochSphereCanvas(coords = bc, modifier = Modifier.size(72.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("q[${bc.qubit}]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                                    Text("θ=${String.format("%.1f°", Math.toDegrees(bc.theta))}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = TextMuted)
                                    Text("P(1)=${String.format("%.0f%%", bc.prob1 * 100)}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Transpiler Output (QASM, Qiskit, Cirq Google Willow, 13th Chamber Q-Token)
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("transpiler_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BYTECODE TRANSPILER",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )

                        val totalWires = maxOf(4, (simulationResult?.numQubits ?: 4), (appliedGates.maxOfOrNull { maxOf(it.targetQubit, it.controlQubit ?: 0, it.controlQubit2 ?: 0) + 1 } ?: 4)).coerceIn(4, 8)

                        IconButton(
                            onClick = {
                                val code = when (transpilerTab) {
                                    0 -> Transpiler.toOpenQasm(appliedGates, totalWires)
                                    1 -> Transpiler.toQiskit(appliedGates, totalWires)
                                    2 -> Transpiler.toCirqGoogleWillow(appliedGates, totalWires)
                                    3 -> Transpiler.toQSAM(appliedGates, totalWires)
                                    else -> Transpiler.toQTokenStream(appliedGates)
                                }
                                clipboardManager.setText(AnnotatedString(code))
                                Toast.makeText(context, "Transpiled code copied!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(28.dp).testTag("btn_copy_code")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = QuantumCyan, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TabRow(
                        selectedTabIndex = transpilerTab,
                        containerColor = ChipBackground,
                        contentColor = QuantumCyan,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[transpilerTab]),
                                color = QuantumCyan
                            )
                        }
                    ) {
                        Tab(selected = transpilerTab == 0, onClick = { transpilerTab = 0 }, text = { Text("OpenQASM", fontSize = 10.sp) })
                        Tab(selected = transpilerTab == 1, onClick = { transpilerTab = 1 }, text = { Text("Qiskit (Py)", fontSize = 10.sp) })
                        Tab(selected = transpilerTab == 2, onClick = { transpilerTab = 2 }, text = { Text("Google Willow", fontSize = 10.sp) })
                        Tab(selected = transpilerTab == 3, onClick = { transpilerTab = 3 }, text = { Text("QSAM 1.0", fontSize = 10.sp) })
                        Tab(selected = transpilerTab == 4, onClick = { transpilerTab = 4 }, text = { Text("Q-Token", fontSize = 10.sp) })
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val totalWires = maxOf(4, (simulationResult?.numQubits ?: 4), (appliedGates.maxOfOrNull { maxOf(it.targetQubit, it.controlQubit ?: 0, it.controlQubit2 ?: 0) + 1 } ?: 4)).coerceIn(4, 8)
                    val codeText = when (transpilerTab) {
                        0 -> Transpiler.toOpenQasm(appliedGates, totalWires)
                        1 -> Transpiler.toQiskit(appliedGates, totalWires)
                        2 -> Transpiler.toCirqGoogleWillow(appliedGates, totalWires)
                        3 -> Transpiler.toQSAM(appliedGates, totalWires)
                        else -> Transpiler.toQTokenStream(appliedGates)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChipBackground)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = codeText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GateChip(gate: AppliedGate, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PanelBorder)
            .clickable(onClick = onRemove)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = gate.type.symbol,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = QuantumCyan
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                Icons.Default.Clear,
                contentDescription = "Remove",
                tint = TextMuted,
                modifier = Modifier.size(10.dp)
            )
        }
    }
}
