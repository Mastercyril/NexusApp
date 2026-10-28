package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quantum.QuantumBackendInfo
import com.example.ui.MainViewModel
import com.example.ui.theme.*

/**
 * CommandCenterScreen: Real-time monitoring of quantum communication status,
 * model performance metrics, and dynamic parameter adjustments.
 */
@Composable
fun CommandCenterScreen(
    viewModel: MainViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToCircuit: () -> Unit,
    onNavigateToCyril: () -> Unit,
    onNavigateToMemory: () -> Unit = {}
) {
    val sroute by viewModel.latestSRoute.collectAsState()
    val modelife by viewModel.modelifeState.collectAsState()
    val backends by viewModel.backends.collectAsState()
    val selectedBackend by viewModel.selectedBackend.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val temperature by viewModel.temperature.collectAsState()
    val noiseDamping by viewModel.noiseDamping.collectAsState()
    val shotCount by viewModel.shotCount.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val activeMemories by viewModel.activeUserMemories.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header: 13th Chamber LLC QAI2 v18
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("command_hero_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ChipBackground)
                                .border(1.dp, PanelBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "XO ALPHA 0.4.0 · QAI2 v18 STANDALONE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(QuantumCyan)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SYSTEM LIVE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = QuantumCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Quantum Nexus",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        text = "13th Chamber LLC autonomous foundation AI model & MCP quantum communication hub. Direct links to IBM Quantum Cloud, Google Willow, and tensor matrix simulators without external proxies.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onNavigateToChat,
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumIndigo),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_quick_chat")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("MCP Chat", fontSize = 12.sp, color = SpaceBlack, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onNavigateToCircuit,
                            colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_quick_circuit")
                        ) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Circuit Lab", fontSize = 12.sp, color = TextPrimary)
                        }

                        Button(
                            onClick = onNavigateToCyril,
                            colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_quick_cyril")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = QuantumViolet, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cyril Link", fontSize = 12.sp, color = TextPrimary)
                        }

                        Button(
                            onClick = onNavigateToMemory,
                            colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_quick_memory")
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Memory", fontSize = 12.sp, color = TextPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Active User Memory Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChipBackground)
                            .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                            .clickable { onNavigateToMemory() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Active User: ${activeProfile?.displayName ?: "Lead Architect"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "🧠 ${activeMemories.size} Memories · Open Bank →",
                            fontSize = 10.sp,
                            color = QuantumCyan
                        )
                    }
                }
            }
        }

        // Real-Time Model Performance Metrics
        item {
            Text(
                text = "MODEL PERFORMANCE METRICS",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = TextMuted,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    title = "LAST QAS",
                    value = String.format("%.3f", sroute.qas),
                    status = "ALIGNMENT",
                    valueColor = QuantumCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "R18 RELEASE",
                    value = String.format("%.3f", sroute.r18Score),
                    status = sroute.gateDecision,
                    valueColor = if (sroute.gateDecision == "PASS") QuantumCyan else QuantumAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    title = "MODELIFE BPM",
                    value = "${modelife.bpm}",
                    status = modelife.cellPhase.label.take(8),
                    valueColor = QuantumIndigo,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "COHERENCE ρ_E",
                    value = String.format("%.3f", modelife.coherence),
                    status = "WINNER: ${sroute.winner.name}",
                    valueColor = QuantumViolet,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quantum Communication Status & Hardware Fleet
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUANTUM COMMUNICATION FLEET",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${backends.size} LINKS ACTIVE",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = QuantumCyan
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(backends) { backend ->
                    BackendFleetChip(
                        backend = backend,
                        isSelected = backend.id == selectedBackend?.id,
                        onSelect = { viewModel.selectBackend(backend) }
                    )
                }
            }
        }

        // Live Telemetry Readout
        item {
            telemetry?.let { tel ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("telemetry_card"),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "LIVE QPU TELEMETRY",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                            }
                            Text(
                                text = tel.status,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = if (tel.status.startsWith("OPERATIONAL")) QuantumCyan else QuantumAmber
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("T1 Relaxation", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.1f", tel.averageT1Microseconds)} μs", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = TextPrimary)
                            }
                            Column {
                                Text("T2 Dephasing", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.1f", tel.averageT2Microseconds)} μs", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = TextPrimary)
                            }
                            Column {
                                Text("Readout Mitigation", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.1f%%", tel.readoutErrorMitigationRate * 100)}", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = QuantumCyan)
                            }
                            Column {
                                Text("Fidelity", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.3f", tel.decoherenceFidelity)}", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = QuantumIndigo)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ChipBackground)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (line in tel.messageLog.takeLast(3)) {
                                Text(
                                    text = line,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dynamic Parameter Adjustments
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dynamic_knobs_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = QuantumIndigo, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DYNAMIC PARAMETER ADJUSTMENTS",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumIndigo
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // AI Softmax Temperature
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("S-Route Temperature (λ)", fontSize = 12.sp, color = TextPrimary)
                        Text(String.format("%.2f", temperature), fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = QuantumIndigo, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = temperature.toFloat(),
                        onValueChange = { viewModel.setTemperature(it.toDouble()) },
                        valueRange = 0.5f..5.0f,
                        colors = SliderDefaults.colors(thumbColor = QuantumIndigo, activeTrackColor = QuantumIndigo),
                        modifier = Modifier.testTag("slider_temperature")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quantum Noise / Decoherence Damping
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Noise / Decoherence Damping (γ)", fontSize = 12.sp, color = TextPrimary)
                        Text(String.format("%.2f", noiseDamping), fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = noiseDamping.toFloat(),
                        onValueChange = { viewModel.setNoiseDamping(it.toDouble()) },
                        valueRange = 0.0f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = QuantumCyan, activeTrackColor = QuantumCyan),
                        modifier = Modifier.testTag("slider_noise")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Shot Count Selector
                    Text("Projective Measurement Shots", fontSize = 12.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(256, 1024, 4096, 8192).forEach { shots ->
                            val isSel = shotCount == shots
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) QuantumCyan else ChipBackground)
                                    .border(1.dp, if (isSel) QuantumCyan else PanelBorder, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setShotCount(shots) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$shots",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) SpaceBlack else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    status: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = PanelDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title, fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                Text(text = status, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = valueColor)
            }
        }
    }
}

@Composable
fun BackendFleetChip(
    backend: QuantumBackendInfo,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) PanelBorder else PanelDark)
            .border(1.dp, if (isSelected) QuantumCyan else PanelBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
            .padding(12.dp)
            .width(160.dp)
            .testTag("backend_chip_${backend.id}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${backend.numQubits} QUBITS",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = QuantumIndigo
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (backend.isOnline) QuantumCyan else QuantumAmber)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = backend.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = backend.provider,
                fontSize = 10.sp,
                color = TextMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "QV: ${backend.quantumVolume} · Queue: ${backend.queueLength}",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = TextMuted
            )
        }
    }
}
