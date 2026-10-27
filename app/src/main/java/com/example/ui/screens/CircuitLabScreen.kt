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

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Presets:", fontSize = 11.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("bell" to "Bell State (|Φ+⟩)", "ghz" to "GHZ (3-Qubit)", "qft" to "Quantum Fourier", "superposition" to "Uniform Superposition")) { (key, label) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChipBackground)
                                    .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setPresetCircuit(key) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("preset_$key")
                            ) {
                                Text(label, fontSize = 11.sp, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Active Applied Gates on Qubit Wires
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "REGISTER WIRES (4 QUBITS)",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    (0..3).forEach { qubitIdx ->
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
                                (0..3).forEach { q ->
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
                                (0..3).forEach { q ->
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

                        IconButton(
                            onClick = {
                                val code = when (transpilerTab) {
                                    0 -> Transpiler.toOpenQasm(appliedGates, 4)
                                    1 -> Transpiler.toQiskit(appliedGates, 4)
                                    2 -> Transpiler.toCirqGoogleWillow(appliedGates, 4)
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
                        Tab(selected = transpilerTab == 3, onClick = { transpilerTab = 3 }, text = { Text("Q-Token", fontSize = 10.sp) })
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val codeText = when (transpilerTab) {
                        0 -> Transpiler.toOpenQasm(appliedGates, 4)
                        1 -> Transpiler.toQiskit(appliedGates, 4)
                        2 -> Transpiler.toCirqGoogleWillow(appliedGates, 4)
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
