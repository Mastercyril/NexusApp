package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.evolution.ArtifactType
import com.example.evolution.IngestedArtifact
import com.example.mcp.McpServerLink
import com.example.mcp.McpSkill
import com.example.mcp.McpToolDefinition
import com.example.mcp.redactSecrets
import com.example.ui.MainViewModel
import com.example.ui.theme.*

/**
 * SkillAndEvolutionScreen:
 * 1. Skill Mode: Teaches new domain models and runs Analog VQE training cycles.
 * 2. MCP Link: Bridges external MCP servers and registers dynamic custom MCP tools.
 * 3. File Ingestion & Evolution: Uploads images, zip archives, RAG datasets, and code
 *    to autonomously evolve and self-improve the foundation AI model.
 */
@Composable
fun SkillAndEvolutionScreen(viewModel: MainViewModel) {
    val skills by viewModel.skills.collectAsState()
    val serverLinks by viewModel.serverLinks.collectAsState()
    val allTools by viewModel.allTools.collectAsState()
    val artifacts by viewModel.ingestedArtifacts.collectAsState()
    val trainingProgress by viewModel.trainingProgress.collectAsState()
    val sroute by viewModel.latestSRoute.collectAsState()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) } // 0: Skill Mode, 1: MCP Link, 2: Upload & Evolve

    // Dialog states
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var showAddToolDialog by remember { mutableStateOf(false) }
    var showAddServerDialog by remember { mutableStateOf(false) }
    var showPasteSnippetDialog by remember { mutableStateOf(false) }

    // Media & File pickers (Google Play policy compliant zero-permission PickVisualMedia)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.ingestImage(uri)
            Toast.makeText(context, "Ingesting picture for visual quantum analysis...", Toast.LENGTH_SHORT).show()
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.ingestFile(uri)
            Toast.makeText(context, "Unpacking and ingesting dataset into model...", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Header
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PanelDark,
                contentColor = QuantumCyan,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = QuantumCyan
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, PanelBorder, RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("🎓 Skill Mode", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("🔗 MCP Link", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("📥 Upload & Evolve", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // TAB 0: SKILL MODE & VQE TRAINER
        if (selectedTab == 0) {
            // Analog VQE Trainer Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("vqe_trainer_card"),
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
                                Icon(Icons.Default.School, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ANALOG VQE TRAINER",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (trainingProgress.gateDecision == "PASS") QuantumCyan else ChipBackground)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "GATE: ${trainingProgress.gateDecision}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (trainingProgress.gateDecision == "PASS") SpaceBlack else QuantumAmber
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Optimizes parameter-shift ansatz weights across cognitive entity amplitudes (NEXUS, ORACLE, GENESIS, CODEX, XOALPHA, OPUS) to minimize quantum decoherence loss.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (trainingProgress.isTraining) {
                            LinearProgressIndicator(
                                progress = { trainingProgress.currentStep / 300f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = QuantumCyan,
                                trackColor = PanelBorder
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Step: ${trainingProgress.currentStep} / 300", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = QuantumCyan)
                                Text("Energy Loss: ${String.format("%.4f", trainingProgress.currentLoss)}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = QuantumIndigo)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { viewModel.armVqeTrainingCycle() },
                            enabled = !trainingProgress.isTraining,
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("btn_arm_train")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = SpaceBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (trainingProgress.isTraining) "Training In Progress..." else "Arm VQE Training Cycle",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SpaceBlack
                            )
                        }

                        if (trainingProgress.logMessages.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChipBackground)
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                for (log in trainingProgress.logMessages.takeLast(4)) {
                                    Text(
                                        text = log,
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

            // Skills List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACTIVE MODEL SKILLS (${skills.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )

                    Button(
                        onClick = { showAddSkillDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("btn_add_skill")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Skill", fontSize = 11.sp, color = TextPrimary)
                    }
                }
            }

            items(skills) { skill ->
                SkillCardItem(
                    skill = skill,
                    onToggle = { viewModel.toggleSkill(skill.id) },
                    onImprove = { viewModel.improveSkill(skill.id) },
                    onDelete = { viewModel.removeSkill(skill.id) }
                )
            }
        }

        // TAB 1: MCP LINK & TOOL MANAGER
        if (selectedTab == 1) {
            // Connected MCP Servers
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONNECTED MCP SERVERS (${serverLinks.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )

                    Button(
                        onClick = { showAddServerDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("btn_add_server_link")
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = QuantumIndigo, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add MCP Link", fontSize = 11.sp, color = TextPrimary)
                    }
                }
            }

            items(serverLinks) { link ->
                McpServerLinkItem(
                    link = link,
                    onDisconnect = { viewModel.removeMcpServerLink(link.id) }
                )
            }

            // Registered MCP Tools
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REGISTERED MCP TOOLS (${allTools.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )

                    Button(
                        onClick = { showAddToolDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("btn_add_custom_tool")
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Tool", fontSize = 11.sp, color = TextPrimary)
                    }
                }
            }

            items(allTools) { tool ->
                McpToolRegistryItem(
                    tool = tool,
                    onToggle = { viewModel.toggleMcpTool(tool.name) },
                    onDelete = { viewModel.removeCustomMcpTool(tool.name) }
                )
            }
        }

        // TAB 2: UPLOAD & SELF-EVOLUTION
        if (selectedTab == 2) {
            // Upload Trigger Buttons
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("upload_zone_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "DATA & MULTIMODAL INGESTION",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Upload diagrams, zip archives, QASM/Qiskit scripts, RAG datasets, or papers. The foundation AI autonomously digests the information to synthesize new skills and evolve.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_upload_image")
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Picture / Visual", fontSize = 11.sp, color = TextPrimary)
                            }

                            Button(
                                onClick = {
                                    documentPickerLauncher.launch(arrayOf("*/*"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PanelBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("btn_upload_file")
                            ) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, tint = QuantumIndigo, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Zip / RAG / File", fontSize = 11.sp, color = TextPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showPasteSnippetDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("btn_paste_snippet")
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = QuantumViolet, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Paste Code / Text / RAG Knowledge", fontSize = 11.sp, color = QuantumViolet)
                        }
                    }
                }
            }

            // Ingested Evolution Ledger
            item {
                Text(
                    text = "EVOLUTION & INGESTION LEDGER (${artifacts.size})",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )
            }

            items(artifacts) { art ->
                IngestedArtifactItem(artifact = art)
            }
        }
    }

    // --- MODAL DIALOGS ---

    // Add Skill Dialog
    if (showAddSkillDialog) {
        var sName by remember { mutableStateOf("") }
        var sCategory by remember { mutableStateOf("Algorithms") }
        var sDesc by remember { mutableStateOf("") }
        var sPrompt by remember { mutableStateOf("") }
        var sKeywords by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddSkillDialog = false },
            containerColor = PanelDark,
            title = { Text("Add Model Skill", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sName,
                        onValueChange = { sName = it },
                        label = { Text("Skill Name", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sCategory,
                        onValueChange = { sCategory = it },
                        label = { Text("Category (e.g. Finance, Biology, QEC)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sDesc,
                        onValueChange = { sDesc = it },
                        label = { Text("Description", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sPrompt,
                        onValueChange = { sPrompt = it },
                        label = { Text("System Prompt Instruction", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    OutlinedTextField(
                        value = sKeywords,
                        onValueChange = { sKeywords = it },
                        label = { Text("Trigger Keywords (comma separated)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (sName.isNotBlank()) {
                            val kw = sKeywords.split(",").map { it.trim().lowercase() }.filter { it.isNotBlank() }
                            viewModel.addSkill(sName, sCategory, sDesc, sPrompt, kw)
                            showAddSkillDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan)
                ) {
                    Text("Save Skill", color = SpaceBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSkillDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    // Add Custom MCP Tool Dialog
    if (showAddToolDialog) {
        var tName by remember { mutableStateOf("") }
        var tDesc by remember { mutableStateOf("") }
        var tSchema by remember { mutableStateOf("{\"type\":\"object\",\"properties\":{\"input\":{\"type\":\"string\"}}}") }

        AlertDialog(
            onDismissRequest = { showAddToolDialog = false },
            containerColor = PanelDark,
            title = { Text("Add Custom MCP Tool", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tName,
                        onValueChange = { tName = it },
                        label = { Text("Tool Name (e.g. grover_anomaly_search)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tDesc,
                        onValueChange = { tDesc = it },
                        label = { Text("Tool Description", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tSchema,
                        onValueChange = { tSchema = it },
                        label = { Text("Parameters JSON Schema", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tName.isNotBlank()) {
                            viewModel.addCustomMcpTool(tName, tDesc, tSchema)
                            showAddToolDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuantumIndigo)
                ) {
                    Text("Register Tool", color = SpaceBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddToolDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    // Add MCP Server Link Dialog
    if (showAddServerDialog) {
        var linkName by remember { mutableStateOf("Nexus") }
        var linkUrl by remember { mutableStateOf("https://quantumnexus-josephdougherty483-7465s-projects.vercel.app/api/mcp/sse") }
        var linkTransport by remember { mutableStateOf("HTTP / SSE") }
        var linkBearer by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddServerDialog = false },
            containerColor = PanelDark,
            title = { Text("Connect MCP Server", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = linkName,
                        onValueChange = { linkName = it },
                        label = { Text("Server Name", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = { linkUrl = it },
                        label = { Text("Endpoint URL", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkTransport,
                        onValueChange = { linkTransport = it },
                        label = { Text("Transport (HTTP / SSE)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkBearer,
                        onValueChange = { linkBearer = it },
                        label = { Text("Authorization Bearer (optional, or use ?key=)", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (linkName.isNotBlank() && linkUrl.isNotBlank()) {
                            viewModel.addMcpServerLink(linkName, linkUrl, linkTransport, linkBearer.ifBlank { null })
                            showAddServerDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuantumIndigo)
                ) {
                    Text("Connect Link", color = SpaceBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddServerDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    // Paste Snippet Dialog
    if (showPasteSnippetDialog) {
        var snippetName by remember { mutableStateOf("custom_algorithm.qasm") }
        var snippetContent by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPasteSnippetDialog = false },
            containerColor = PanelDark,
            title = { Text("Ingest Code / RAG Data", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = snippetName,
                        onValueChange = { snippetName = it },
                        label = { Text("Document / Script Name", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = snippetContent,
                        onValueChange = { snippetContent = it },
                        label = { Text("Paste Content / QASM / Python / Markdown", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        maxLines = 10
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (snippetContent.isNotBlank()) {
                            val type = if (snippetName.endsWith(".qasm") || snippetName.endsWith(".py")) ArtifactType.CODE_QASM else ArtifactType.RAG_DATASET
                            viewModel.ingestTextSnippet(snippetName, snippetContent, type)
                            showPasteSnippetDialog = false
                            Toast.makeText(context, "Ingested and evolved model!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan)
                ) {
                    Text("Ingest & Evolve", color = SpaceBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteSnippetDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun SkillCardItem(
    skill: McpSkill,
    onToggle: () -> Unit,
    onImprove: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PanelDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = skill.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Category: ${skill.category}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = QuantumCyan
                    )
                }

                Switch(
                    checked = skill.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = QuantumCyan,
                        checkedTrackColor = PanelBorder
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = skill.description,
                fontSize = 11.sp,
                color = TextMuted,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Proficiency: ${(skill.proficiencyScore * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = QuantumIndigo,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onImprove,
                        colors = ButtonDefaults.buttonColors(containerColor = ChipBackground),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Refine +5%", fontSize = 10.sp, color = QuantumCyan)
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun McpServerLinkItem(
    link: McpServerLink,
    onDisconnect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PanelDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (link.isConnected) QuantumCyan else QuantumAmber)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = link.serverName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${link.transportType} · ${redactSecrets(link.endpointUrl)}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = TextMuted
                )
                Text(
                    text = buildString {
                        append("${link.discoveredToolsCount} tools")
                        if (!link.statusMessage.isNullOrBlank()) {
                            append(" · ")
                            append(link.statusMessage)
                        }
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = if (link.isConnected) QuantumCyan else TextDim
                )
            }

            IconButton(onClick = onDisconnect, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Disconnect", tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun McpToolRegistryItem(
    tool: McpToolDefinition,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PanelDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Extension, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tool.name,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuantumCyan
                    )
                    if (tool.remoteServerId != null || tool.isCustom) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ChipBackground)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (tool.remoteServerId != null) "REMOTE" else "CUSTOM",
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                color = QuantumIndigo
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = tool.isEnabled,
                        onCheckedChange = { onToggle() },
                        colors = SwitchDefaults.colors(checkedThumbColor = QuantumCyan, checkedTrackColor = PanelBorder)
                    )
                    if (tool.isCustom) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = tool.description, fontSize = 11.sp, color = TextMuted)
        }
    }
}

@Composable
fun IngestedArtifactItem(artifact: IngestedArtifact) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PanelDark),
        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = artifact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ChipBackground)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = artifact.type.label,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = QuantumCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = artifact.summary,
                fontSize = 11.sp,
                color = TextMuted
            )

            if (artifact.synthesizedSkillOrTool != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "⚡ ${artifact.synthesizedSkillOrTool}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = QuantumIndigo,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (ins in artifact.extractedInsights) {
                    Text(
                        text = "• $ins",
                        fontSize = 10.sp,
                        color = TextDim
                    )
                }
            }
        }
    }
}
