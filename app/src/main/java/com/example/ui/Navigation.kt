package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*

import androidx.compose.material.icons.filled.Psychology

enum class AppDestination(val route: String, val title: String, val icon: ImageVector) {
    COMMAND("command", "Command", Icons.Default.Dashboard),
    CHAT("chat", "QAI MCP", Icons.AutoMirrored.Filled.Chat),
    CIRCUIT("circuit", "Circuit", Icons.Default.Memory),
    MEMORY("memory", "Memory", Icons.Default.Psychology),
    CYRIL("cyril", "Cyril Link", Icons.Default.Mic),
    DOMAINS("domains", "Drug Discovery", Icons.Default.Analytics),
    SKILLS("skills", "Skills & MCP", Icons.Default.School),
    INSPECTOR("inspector", "Inspector", Icons.Default.Terminal)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: MainViewModel) {
    var currentDestination by remember { mutableStateOf(AppDestination.COMMAND) }

    // Handle hardware back button
    BackHandler(enabled = currentDestination != AppDestination.COMMAND) {
        currentDestination = AppDestination.COMMAND
    }

    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            // Tablet / Landscape Canonical Layout: NavigationRail
            Row(modifier = Modifier.fillMaxSize().background(SpaceBlack)) {
                NavigationRail(
                    containerColor = PanelDark,
                    contentColor = TextPrimary,
                    modifier = Modifier.fillMaxHeight().border(1.dp, PanelBorder)
                ) {
                    Spacer(modifier = Modifier.size(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ChipBackground)
                            .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("XO", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = QuantumCyan)
                    }
                    Spacer(modifier = Modifier.size(24.dp))

                    AppDestination.values().forEach { dest ->
                        val isSelected = currentDestination == dest
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { currentDestination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.title) },
                            label = { Text(dest.title, fontSize = 10.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = QuantumCyan,
                                selectedTextColor = QuantumCyan,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = PanelBorder
                            )
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ScreenContent(currentDestination, viewModel) {
                        currentDestination = it
                    }
                }
            }
        } else {
            // Handheld Mobile Layout: Scaffold with TopBar and Bottom NavigationBar
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = SpaceBlack,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ChipBackground)
                                        .border(1.dp, PanelBorder, RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("XO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = QuantumCyan, fontFamily = FontFamily.Monospace)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("QUANTUM NEXUS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, letterSpacing = 1.sp)
                                    Text("13TH CHAMBER LLC · QAI2 v18", fontSize = 9.sp, color = QuantumIndigo, letterSpacing = 0.5.sp)
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = SpaceBlack,
                            titleContentColor = TextPrimary
                        ),
                        modifier = Modifier.border(0.5.dp, PanelBorder)
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = PanelDark,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp,
                        modifier = Modifier.border(1.dp, PanelBorder).testTag("bottom_nav_bar")
                    ) {
                        AppDestination.values().forEach { dest ->
                            val isSelected = currentDestination == dest
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = dest.title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.title,
                                        fontSize = 9.sp,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = QuantumCyan,
                                    selectedTextColor = QuantumCyan,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = PanelBorder
                                ),
                                modifier = Modifier.testTag("nav_item_${dest.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ScreenContent(currentDestination, viewModel) {
                        currentDestination = it
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenContent(
    destination: AppDestination,
    viewModel: MainViewModel,
    onNavigate: (AppDestination) -> Unit
) {
    when (destination) {
        AppDestination.COMMAND -> CommandCenterScreen(
            viewModel = viewModel,
            onNavigateToChat = { onNavigate(AppDestination.CHAT) },
            onNavigateToCircuit = { onNavigate(AppDestination.CIRCUIT) },
            onNavigateToCyril = { onNavigate(AppDestination.CYRIL) },
            onNavigateToMemory = { onNavigate(AppDestination.MEMORY) }
        )
        AppDestination.CHAT -> McpChatScreen(viewModel = viewModel)
        AppDestination.CIRCUIT -> CircuitLabScreen(viewModel = viewModel)
        AppDestination.MEMORY -> UserMemoryScreen(viewModel = viewModel)
        AppDestination.CYRIL -> CyrilLinkScreen(viewModel = viewModel)
        AppDestination.DOMAINS -> DomainsScreen(viewModel = viewModel, onNavigateToCircuit = { onNavigate(AppDestination.CIRCUIT) })
        AppDestination.SKILLS -> SkillAndEvolutionScreen(viewModel = viewModel)
        AppDestination.INSPECTOR -> McpInspectorScreen(viewModel = viewModel)
    }
}
