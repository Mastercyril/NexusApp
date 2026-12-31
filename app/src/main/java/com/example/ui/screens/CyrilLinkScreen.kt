package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.components.QuantumWaveform
import com.example.ui.theme.*

/**
 * CyrilLinkScreen: PAL / Humanoid Presence Frame featuring chamber.jpg asset,
 * audio conversation link, and live quantum telemetry overlays.
 */
@Composable
fun CyrilLinkScreen(viewModel: MainViewModel) {
    val cyril = viewModel.cyrilLink
    val isSpeaking by cyril.isSpeaking.collectAsState()
    val isListening by cyril.isListening.collectAsState()
    val lastSpoken by cyril.lastSpokenText.collectAsState()
    val transcript by cyril.recognizedTranscript.collectAsState()
    val audioAmps by cyril.audioWaveAmplitudes.collectAsState()
    val sroute by viewModel.latestSRoute.collectAsState()
    val modelife by viewModel.modelifeState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Humanoid Presence Video/Frame Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyril_presence_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    // Image with HUD overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.chamber),
                            contentDescription = "Cyril Link Presence",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Top HUD Bar overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SpaceBlack.copy(alpha = 0.72f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isSpeaking) QuantumCyan else QuantumIndigo)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "CYRIL LINK · PAL ACTIVE",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }

                                Text(
                                    text = "BPM: ${modelife.bpm} · ρ_E: ${String.format("%.3f", modelife.coherence)}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = QuantumCyan
                                )
                            }
                        }

                        // Bottom Waveform HUD overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(SpaceBlack.copy(alpha = 0.75f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isSpeaking) "SPEAKING" else if (isListening) "LISTENING" else "PRESENCE READY",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSpeaking || isListening) QuantumCyan else TextMuted
                                )

                                QuantumWaveform(amplitudes = audioAmps, isActive = isSpeaking || isListening)
                            }
                        }
                    }

                    // Controls below video frame
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    cyril.startListening { heard ->
                                        viewModel.sendMessage(heard)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = QuantumIndigo),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_cyril_listen")
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, tint = SpaceBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isListening) "Listening..." else "Hear", fontSize = 12.sp, color = SpaceBlack, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    cyril.speak("13th Chamber Cyril Link online. Kernel S-Route active with QAS ${String.format("%.3f", sroute.qas)}. Ready for quantum simulation and execution.")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_cyril_speak")
                            ) {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Speak", fontSize = 12.sp, color = TextPrimary)
                            }

                            Button(
                                onClick = {
                                    cyril.stopSpeaking()
                                    cyril.stopListening()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("btn_cyril_stop")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = QuantumRose, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Live Speech Logs & Pipeline
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ANALOG HANDOFF PIPELINE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuantumViolet
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChipBackground)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "hear    Android SpeechRecognizer + AudioWave telemetry\n" +
                                    "llm     13th Chamber QAI2 v18 Standalone Foundation Model\n" +
                                    "speak   Local TextToSpeech Engine (0.95 pitch, 1.02x rate)\n" +
                                    "route   QAI2 v18 S-Route (NEXUS…OPUS amplitudes)\n" +
                                    "score   R18 Release Gate: ${String.format("%.3f", sroute.r18Score)} [${sroute.gateDecision}]\n" +
                                    "qlink   13th Chamber quantum hardware direct API link",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextPrimary,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Latest Transcript Heard:", fontSize = 10.sp, color = TextMuted)
                    Text(
                        text = transcript.ifBlank { "(No incoming voice audio yet)" },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = if (transcript.isNotBlank()) QuantumCyan else TextDim
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Last Synthesized Statement:", fontSize = 10.sp, color = TextMuted)
                    Text(
                        text = lastSpoken,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
