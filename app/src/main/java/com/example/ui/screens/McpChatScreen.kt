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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mcp.McpChatMessage
import com.example.mcp.MessageSender
import com.example.ui.MainViewModel
import com.example.ui.components.McpToolCard
import com.example.ui.components.QuantumWaveform
import com.example.ui.theme.*

/**
 * McpChatScreen: Advanced autonomous Model Context Protocol chat interface
 * powered by the 13th Chamber LLC QAI2 v18 Foundation AI.
 */
@Composable
fun McpChatScreen(viewModel: MainViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isThinking by viewModel.isAiThinking.collectAsState()
    val isListening by viewModel.cyrilLink.isListening.collectAsState()
    val audioAmps by viewModel.cyrilLink.audioWaveAmplitudes.collectAsState()

    val activeProfile by viewModel.activeProfile.collectAsState()
    val nexusBrain by viewModel.nexusBrainEnabled.collectAsState()
    val userMemories by viewModel.activeUserMemories.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()
    var showUserPickerMenu by remember { mutableStateOf(false) }

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = listOf(
        "Explain 13th Chamber QSAM, ESCORT, SCORE, ARQQ and QEL",
        "What do you remember from my long-term memory?",
        "Compile QSAM circuit for 4-qubit GHZ state",
        "Remember that my target backend is IBM Brisbane",
        "Transpile circuit to Qiskit and QASM",
        "Run VQE ground state on H2 molecule",
        "Optimize stock portfolio using QAOA"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Chat Header Banner with User Profile & Memory indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelDark)
                .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "13TH CHAMBER MCP FOUNDATION AI",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuantumCyan
                )
                Text(
                    text = if (nexusBrain) {
                        "Nexus brain on · falls back to the local 13th Chamber path"
                    } else {
                        "QSAM · ESCORT · SCORE · ARQQ · QEL · QTOKENS · QLINK"
                    },
                    fontSize = 9.sp,
                    color = TextMuted
                )
            }

            // User Memory Pill / Switcher
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(ChipBackground)
                        .border(1.dp, QuantumCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable { showUserPickerMenu = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val initial = activeProfile?.displayName?.take(1)?.uppercase() ?: "U"
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(QuantumCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initial, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SpaceBlack)
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = (activeProfile?.displayName?.take(12) ?: "User") + " (${userMemories.size})",
                        fontSize = 10.sp,
                        color = TextPrimary
                    )
                }

                DropdownMenu(
                    expanded = showUserPickerMenu,
                    onDismissRequest = { showUserPickerMenu = false },
                    modifier = Modifier.background(PanelDark).border(1.dp, PanelBorder)
                ) {
                    Text(
                        "Switch User Memory Bank",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuantumCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    allProfiles.forEach { profile ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(profile.displayName, fontSize = 11.sp, color = TextPrimary)
                                    Text(profile.roleOrTitle, fontSize = 9.sp, color = TextMuted)
                                }
                            },
                            onClick = {
                                viewModel.switchUserProfile(profile.userId)
                                showUserPickerMenu = false
                            }
                        )
                    }
                }
            }

            if (isListening) {
                Spacer(modifier = Modifier.width(8.dp))
                QuantumWaveform(amplitudes = audioAmps, isActive = true)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                ChatMessageItem(message = msg)
            }

            if (isThinking) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = QuantumCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (nexusBrain) {
                                "Asking Nexus brain..."
                            } else {
                                "Synthesizing quantum S-Route amplitudes & dispatching MCP tools..."
                            },
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = QuantumIndigo
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Quick Suggestion Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
        ) {
            items(quickPrompts) { prompt ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ChipBackground)
                        .border(1.dp, PanelBorder, RoundedCornerShape(999.dp))
                        .clickable {
                            inputText = prompt
                            viewModel.sendMessage(prompt)
                            inputText = ""
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = prompt,
                        fontSize = 10.sp,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }
        }

        // Input Field & Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = {
                    if (isListening) {
                        viewModel.cyrilLink.stopListening()
                    } else {
                        viewModel.cyrilLink.startListening { spoken ->
                            inputText = spoken
                            viewModel.sendMessage(spoken)
                            inputText = ""
                        }
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isListening) QuantumCyan else PanelDark)
                    .border(1.dp, if (isListening) QuantumCyan else PanelBorder, CircleShape)
                    .testTag("btn_voice_input")
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = "Voice",
                    tint = if (isListening) SpaceBlack else QuantumCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask the kernel, design circuits, map telemetry...", fontSize = 12.sp, color = TextDim) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank()) {
                            val text = inputText.trim()
                            inputText = ""
                            viewModel.sendMessage(text)
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = QuantumIndigo,
                    unfocusedBorderColor = PanelBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = QuantumCyan
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val text = inputText
                        inputText = ""
                        viewModel.sendMessage(text)
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(QuantumIndigo)
                    .testTag("btn_send_chat")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = SpaceBlack,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ChatMessageItem(message: McpChatMessage) {
    val isUser = message.sender == MessageSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        // Sender and Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Text(
                text = if (isUser) "YOU" else "13TH CHAMBER FOUNDATION",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (isUser) QuantumIndigo else QuantumCyan
            )

            if (!isUser && message.sRouteWinner != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ChipBackground)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "ENTITY: ${message.sRouteWinner}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = QuantumViolet
                    )
                }
            }

            if (!isUser && message.qasScore != null) {
                Text(
                    text = "QAS: ${String.format("%.3f", message.qasScore)}",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextMuted
                )
            }
        }

        // Message Bubble
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = if (isUser) 0.85f else 0.98f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isUser) PanelBorder else PanelDark)
                .border(1.dp, if (isUser) QuantumIndigo.copy(alpha = 0.5f) else PanelBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = message.text,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )

                // Tool Calls & Results
                if (message.toolCalls.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (tc in message.toolCalls) {
                            val res = message.toolResults.find { it.callId == tc.callId || it.toolName == tc.toolName }
                            McpToolCard(toolCall = tc, toolResult = res)
                        }
                    }
                }
            }
        }
    }
}
