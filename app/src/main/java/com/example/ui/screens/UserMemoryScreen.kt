package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memory.LongTermMemoryEntity
import com.example.memory.MemoryCategory
import com.example.memory.UserProfileEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * UserMemoryScreen: Multi-user profile management and individual long-term memory hub.
 * Stores durable quantum circuit runs, QSAM code, user-stated preferences, research notes,
 * and cognitive milestones with 13th Chamber QAS alignment tracking.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserMemoryScreen(viewModel: MainViewModel) {
    val profiles by viewModel.allProfiles.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val memories by viewModel.activeUserMemories.collectAsState()
    val searchQuery by viewModel.memorySearchQuery.collectAsState()

    var selectedCategoryFilter by remember { mutableStateOf<MemoryCategory?>(null) }
    var showAddMemoryDialog by remember { mutableStateOf(false) }
    var showAddUserDialog by remember { mutableStateOf(false) }

    val filteredMemories = remember(memories, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) {
            memories
        } else {
            memories.filter { it.category == selectedCategoryFilter!!.name }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(12.dp)
    ) {
        // --- 1. USER PROFILE SWITCHER BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "INDIVIDUAL USER MEMORY HUB",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuantumCyan
                )
                Text(
                    text = "Isolated cognitive banks · Room SQLite persistence · QAS tracking",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Button(
                onClick = { showAddUserDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PanelDark),
                modifier = Modifier
                    .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                    .testTag("add_user_profile_button"),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Profile", tint = QuantumCyan, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New User", fontSize = 11.sp, color = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Horizontal Profile Switcher
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(profiles) { profile ->
                val isActive = profile.userId == activeProfile?.userId
                val avatarColor = runCatching { Color(android.graphics.Color.parseColor(profile.avatarColorHex)) }.getOrDefault(QuantumCyan)

                Card(
                    onClick = { viewModel.switchUserProfile(profile.userId) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) ChipBackground else PanelDark
                    ),
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isActive) QuantumCyan else PanelBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .testTag("user_profile_card_${profile.userId}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(avatarColor.copy(alpha = 0.25f))
                                .border(1.dp, avatarColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = avatarColor
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = profile.displayName,
                                fontSize = 12.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isActive) QuantumCyan else TextPrimary
                            )
                            Text(
                                text = profile.preferredBackend,
                                fontSize = 9.sp,
                                color = TextMuted
                            )
                        }
                        if (isActive) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(QuantumCyan)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 2. ACTIVE USER HEADER CARD ---
        activeProfile?.let { user ->
            Card(
                colors = CardDefaults.cardColors(containerColor = PanelDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = QuantumCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(user.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("(${user.roleOrTitle})", fontSize = 11.sp, color = TextMuted)
                        }

                        if (profiles.size > 1) {
                            IconButton(
                                onClick = { viewModel.deleteUserProfile(user.userId) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Profile", tint = TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (user.bioNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(user.bioNotes, fontSize = 10.sp, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🧠 ${memories.size} Memories Stored", fontSize = 10.sp, color = QuantumCyan)
                        val avgQas = if (memories.isNotEmpty()) memories.map { it.qasScore }.average() else 0.95
                        Text("⭐ Avg QAS: ${String.format("%.3f", avgQas)}", fontSize = 10.sp, color = QuantumCyan)
                        Text("⚡ Backend: ${user.preferredBackend.take(12)}", fontSize = 10.sp, color = QuantumViolet)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 3. SEARCH & CATEGORY CHIPS ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setMemorySearchQuery(it) },
            placeholder = { Text("Search user memories, QSAM code, tags...", fontSize = 11.sp, color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setMemorySearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(14.dp))
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("memory_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PanelDark,
                unfocusedContainerColor = PanelDark,
                focusedBorderColor = QuantumCyan,
                unfocusedBorderColor = PanelBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryFilter == null,
                    onClick = { selectedCategoryFilter = null },
                    label = { Text("ALL (${memories.size})", fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChipBackground,
                        selectedLabelColor = QuantumCyan,
                        containerColor = PanelDark,
                        labelColor = TextMuted
                    )
                )
            }
            items(MemoryCategory.values()) { cat ->
                val count = memories.count { it.category == cat.name }
                FilterChip(
                    selected = selectedCategoryFilter == cat,
                    onClick = { selectedCategoryFilter = if (selectedCategoryFilter == cat) null else cat },
                    label = { Text("${cat.displayName} ($count)", fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChipBackground,
                        selectedLabelColor = QuantumCyan,
                        containerColor = PanelDark,
                        labelColor = TextMuted
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- 4. ACTION BAR (Add Memory & Synthesize from Chat) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showAddMemoryDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan),
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_memory_button"),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = SpaceBlack, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Memory", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpaceBlack)
            }

            Button(
                onClick = { viewModel.synthesizeMemoryFromChat() },
                colors = ButtonDefaults.buttonColors(containerColor = PanelDark),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, QuantumViolet, RoundedCornerShape(8.dp))
                    .testTag("synthesize_chat_memory_button"),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = QuantumViolet, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Synthesize Chat", fontSize = 11.sp, color = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 5. MEMORY ITEMS LIST ---
        if (filteredMemories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PanelDark)
                    .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No Long-Term Memories Found", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Click 'Add Memory' or chat with QAI Foundation to autonomously extract user facts and circuit runs.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredMemories, key = { it.memoryId }) { mem ->
                    MemoryCard(
                        memory = mem,
                        onDelete = { viewModel.deleteUserMemory(mem.memoryId) }
                    )
                }
            }
        }
    }

    // --- DIALOG: ADD USER MEMORY ---
    if (showAddMemoryDialog) {
        AddMemoryModal(
            onDismiss = { showAddMemoryDialog = false },
            onConfirm = { cat, title, content, tags ->
                viewModel.addUserMemory(cat, title, content, tags)
                showAddMemoryDialog = false
            }
        )
    }

    // --- DIALOG: ADD USER PROFILE ---
    if (showAddUserDialog) {
        AddUserProfileModal(
            onDismiss = { showAddUserDialog = false },
            onConfirm = { name, role, colorHex, backend ->
                viewModel.createUserProfile(name, role, colorHex, backend)
                showAddUserDialog = false
            }
        )
    }
}

@Composable
fun MemoryCard(
    memory: LongTermMemoryEntity,
    onDelete: () -> Unit
) {
    val cat = runCatching { MemoryCategory.valueOf(memory.category) }.getOrDefault(MemoryCategory.FACTUAL)
    val catColor = when (cat) {
        MemoryCategory.PREFERENCE -> QuantumCyan
        MemoryCategory.CIRCUIT_EXPERIMENT -> QuantumViolet
        MemoryCategory.RESEARCH_NOTE -> QuantumCyan
        MemoryCategory.FACTUAL -> QuantumAmber
        MemoryCategory.EPISODIC_SUMMARY -> QuantumIndigo
    }

    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault()) }
    val dateString = remember(memory.createdAt) { dateFormat.format(Date(memory.createdAt)) }

    Card(
        colors = CardDefaults.cardColors(containerColor = PanelDark),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PanelBorder, RoundedCornerShape(10.dp))
            .testTag("memory_item_${memory.memoryId}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header: Category, QAS score, and Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(catColor.copy(alpha = 0.15f))
                            .border(1.dp, catColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(cat.displayName.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = catColor)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ChipBackground)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("QAS ${String.format("%.3f", memory.qasScore)}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = QuantumCyan)
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(22.dp)
                        .testTag("delete_memory_${memory.memoryId}")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Delete Memory", tint = TextMuted, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title
            Text(
                text = memory.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Content
            Text(
                text = memory.content,
                fontSize = 11.sp,
                color = TextMuted,
                lineHeight = 15.sp
            )

            if (memory.tags.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    memory.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(4).forEach { tag ->
                        Text(
                            text = "#$tag",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Footer metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Source: ${memory.source} · Recalls: ${memory.recallCount}",
                    fontSize = 9.sp,
                    color = TextMuted
                )
                Text(
                    text = dateString,
                    fontSize = 9.sp,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun AddMemoryModal(
    onDismiss: () -> Unit,
    onConfirm: (MemoryCategory, String, String, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(MemoryCategory.FACTUAL) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Store User Long-Term Memory", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = QuantumCyan)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Category:", fontSize = 10.sp, color = TextMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(MemoryCategory.values()) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.displayName, fontSize = 9.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Memory Title", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_memory_title_input")
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Memory Content / Fact / Circuit Detail", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("add_memory_content_input")
                )

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated, e.g. qsam, escort, vqe)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onConfirm(selectedCategory, title, content, tags)
                    }
                },
                enabled = title.isNotBlank() && content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan),
                modifier = Modifier.testTag("confirm_add_memory_button")
            ) {
                Text("Store Memory", color = SpaceBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted, fontSize = 11.sp)
            }
        },
        containerColor = PanelDark
    )
}

@Composable
fun AddUserProfileModal(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Quantum Researcher") }
    var backend by remember { mutableStateOf("IBM Brisbane (127Q)") }
    var colorHex by remember { mutableStateOf("#00E5FF") }

    val colors = listOf("#00E5FF", "#39FF14", "#FF007F", "#FFD700", "#7D8CFF")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Create New User Profile", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = QuantumCyan)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("User Display Name", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_user_name_input")
                )

                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role or Specialty", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = backend,
                    onValueChange = { backend = it },
                    label = { Text("Preferred Quantum Hardware", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Profile Avatar Color:", fontSize = 10.sp, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEach { c ->
                        val col = runCatching { Color(android.graphics.Color.parseColor(c)) }.getOrDefault(QuantumCyan)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(2.dp, if (colorHex == c) Color.White else Color.Transparent, CircleShape)
                                .clickable { colorHex = c }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, role, colorHex, backend)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = QuantumCyan),
                modifier = Modifier.testTag("confirm_create_profile_button")
            ) {
                Text("Create Profile", color = SpaceBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted, fontSize = 11.sp)
            }
        },
        containerColor = PanelDark
    )
}
