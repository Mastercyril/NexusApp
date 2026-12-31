package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mcp.MessageDirection
import com.example.ui.MainViewModel
import com.example.ui.theme.*

/**
 * McpInspectorScreen: Live MCP JSON-RPC 2.0 message log, Modelife episode ledger,
 * and hardware API settings.
 */
@Composable
fun McpInspectorScreen(viewModel: MainViewModel) {
    val rpcMessages by viewModel.rpcMessages.collectAsState()
    val modelife by viewModel.modelifeState.collectAsState()
    val ibmToken by viewModel.ibmToken.collectAsState()
    val geminiKey by viewModel.geminiApiKey.collectAsState()
    val nexusKey by viewModel.nexusKey.collectAsState()
    val nexusBrain by viewModel.nexusBrainEnabled.collectAsState()
    val nexusSync by viewModel.nexusSyncStatus.collectAsState()
    val context = LocalContext.current

    var tokenInput by remember(ibmToken) { mutableStateOf(ibmToken) }
    var geminiKeyInput by remember(geminiKey) { mutableStateOf(geminiKey) }
    var nexusKeyInput by remember(nexusKey) { mutableStateOf(nexusKey) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // API Configuration Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("api_config_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "QUANTUM HARDWARE & CLOUD API TOKENS",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("IBM Quantum Platform API Token:", fontSize = 11.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        placeholder = { Text("Enter IBM Quantum token from quantum.cloud.ibm.com", fontSize = 11.sp, color = TextDim) },
                        modifier = Modifier.fillMaxWidth().testTag("input_ibm_token"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = QuantumCyan,
                            unfocusedBorderColor = PanelBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Nexus Model Key (Optional Cloud Enhancement):", fontSize = 11.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = geminiKeyInput,
                        onValueChange = { geminiKeyInput = it },
                        placeholder = { Text("Optional Nexus Model Key (Secrets Panel)", fontSize = 11.sp, color = TextDim) },
                        modifier = Modifier.fillMaxWidth().testTag("input_gemini_key"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = QuantumIndigo,
                            unfocusedBorderColor = PanelBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Nexus API key (stored encrypted on this device):", fontSize = 11.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = nexusKeyInput,
                        onValueChange = { nexusKeyInput = it },
                        placeholder = { Text("Enter the Nexus key from Settings", fontSize = 11.sp, color = TextDim) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("input_nexus_key"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = QuantumCyan,
                            unfocusedBorderColor = PanelBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nexus brain", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Chat uses the live Nexus brain (POST /api/chat). Offline or errors fall back to the local 13th Chamber path.",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = nexusBrain,
                            onCheckedChange = { viewModel.setNexusBrainEnabled(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = QuantumCyan, checkedTrackColor = PanelBorder),
                            modifier = Modifier.testTag("switch_nexus_brain")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = nexusSync,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = TextMuted,
                        modifier = Modifier.testTag("nexus_sync_status")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.setIbmToken(tokenInput)
                            viewModel.setGeminiApiKey(geminiKeyInput)
                            viewModel.setNexusKey(nexusKeyInput)
                            Toast.makeText(context, "Credentials saved on this device", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.End).testTag("btn_save_tokens")
                    ) {
                        Text("Save Credentials", fontSize = 11.sp, color = SpaceBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live JSON-RPC 2.0 Bus
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("json_rpc_card"),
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
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = QuantumIndigo, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "MCP JSON-RPC 2.0 BUS MONITOR",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuantumIndigo
                            )
                        }

                        Text("${rpcMessages.size} events", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (rpcMessages.isEmpty()) {
                        Text("No MCP JSON-RPC turns dispatched yet.", fontSize = 11.sp, color = TextDim)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (msg in rpcMessages.takeLast(8)) {
                                val dirLabel = when (msg.direction) {
                                    MessageDirection.INCOMING_REQUEST -> "→ REQ"
                                    MessageDirection.OUTGOING_RESPONSE -> "← RES"
                                    MessageDirection.INTERNAL_DISPATCH -> "⚡ DISP"
                                }
                                val dirColor = when (msg.direction) {
                                    MessageDirection.INCOMING_REQUEST -> QuantumCyan
                                    MessageDirection.OUTGOING_RESPONSE -> QuantumIndigo
                                    MessageDirection.INTERNAL_DISPATCH -> QuantumViolet
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ChipBackground)
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "$dirLabel [${msg.method}]",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = dirColor,
                                        modifier = Modifier.width(110.dp)
                                    )
                                    Text(
                                        text = msg.payloadJson,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = TextPrimary,
                                        lineHeight = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modelife Episode Ledger
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("modelife_episodes_card"),
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timeline, contentDescription = null, tint = QuantumViolet, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MODELIFE EPISODE LEDGER",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumViolet
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (modelife.episodes.isEmpty()) {
                        Text("No episodes logged yet.", fontSize = 11.sp, color = TextDim)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (ep in modelife.episodes.takeLast(8).reversed()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ChipBackground)
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ep.timestamp,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = TextMuted,
                                        modifier = Modifier.width(55.dp)
                                    )
                                    Text(
                                        text = ep.phase,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuantumCyan,
                                        modifier = Modifier.width(85.dp)
                                    )
                                    Text(
                                        text = ep.message,
                                        fontSize = 11.sp,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
