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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

/**
 * DomainsScreen: Biological Quantum Simulation and Stock Market Financial QAOA Optimization.
 */
@Composable
fun DomainsScreen(viewModel: MainViewModel) {
    val bioResult by viewModel.bioResult.collectAsState()
    val stockResult by viewModel.stockResult.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Biological, 1: Financial Markets
    var selectedMolecule by remember { mutableStateOf("H2") }
    var bondDistance by remember { mutableStateOf(0.7414f) }
    var riskAversion by remember { mutableStateOf(0.50f) }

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
                    text = { Text("🧬 Biological Quantum VQE", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("📈 Stock Markets & QAOA", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        if (selectedTab == 0) {
            // BIOLOGICAL QUANTUM
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("bio_config_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "MOLECULAR HAMILTONIAN TARGET",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("H2" to "H₂ Molecule", "LiH" to "LiH Hydride", "DNA_GC_PAIR" to "DNA G-C Pair").forEach { (mol, label) ->
                                val isSel = selectedMolecule == mol
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) QuantumCyan else ChipBackground)
                                        .border(1.dp, if (isSel) QuantumCyan else PanelBorder, RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedMolecule = mol
                                            viewModel.runBiologicalVqe(mol, bondDistance.toDouble())
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) SpaceBlack else TextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Interatomic Bond Distance (R)", fontSize = 12.sp, color = TextPrimary)
                            Text("${String.format("%.3f", bondDistance)} Å", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = bondDistance,
                            onValueChange = {
                                bondDistance = it
                                viewModel.runBiologicalVqe(selectedMolecule, it.toDouble())
                            },
                            valueRange = 0.4f..2.5f,
                            colors = SliderDefaults.colors(thumbColor = QuantumCyan, activeTrackColor = QuantumCyan),
                            modifier = Modifier.testTag("slider_bond_distance")
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("bio_results_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "VQE CONVERGENCE TELEMETRY",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("VQE Ground State", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.4f", bioResult.groundStateEnergyHartree)} Ha", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Exact FCI Energy", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.4f", bioResult.exactFCIHartree)} Ha", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = QuantumIndigo, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("VQE Iterations", fontSize = 10.sp, color = TextMuted)
                                Text("${bioResult.convergenceStepCount} steps", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = TextPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Proton Tunneling Probability Rate:", fontSize = 10.sp, color = TextMuted)
                        Text(
                            text = "${String.format("%.2e", bioResult.protonTunnelingRateSInv)} s⁻¹",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = QuantumViolet,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ChipBackground)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = bioResult.explanation,
                                fontSize = 11.sp,
                                color = TextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        } else {
            // FINANCIAL STOCK MARKETS & QAOA
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("financial_config_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "QAOA PORTFOLIO OPTIMIZATION",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumIndigo
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Risk Aversion Factor (γ)", fontSize = 12.sp, color = TextPrimary)
                            Text(String.format("%.2f", riskAversion), fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = QuantumIndigo, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = riskAversion,
                            onValueChange = {
                                riskAversion = it
                                viewModel.runFinancialQaoa(it.toDouble())
                            },
                            valueRange = 0.05f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = QuantumIndigo, activeTrackColor = QuantumIndigo),
                            modifier = Modifier.testTag("slider_risk_aversion")
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("financial_results_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "OPTIMAL QAOA ASSET ALLOCATION",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Expected Return", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.1f%%", stockResult.expectedPortfolioReturn * 100)}", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = QuantumCyan, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Portfolio Volatility", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.1f%%", stockResult.portfolioVolatility * 100)}", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = QuantumAmber, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Sharpe Ratio", fontSize = 10.sp, color = TextMuted)
                                Text("${String.format("%.2f", stockResult.sharpeRatio)}", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = QuantumIndigo, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Optimal Stock Ticker Allocation:", fontSize = 10.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))

                        for (asset in stockResult.assets) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = asset.ticker,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = QuantumCyan,
                                    modifier = Modifier.width(55.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PanelBorder)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .fillMaxWidth(fraction = asset.optimalWeightQaoa.toFloat())
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(QuantumIndigo)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = "${(asset.optimalWeightQaoa * 100).toInt()}%",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    modifier = Modifier.width(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ChipBackground)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Grover Arbitrage Engine: Detected ${stockResult.arbitrageOpportunitiesDetected} cross-exchange triangular arbitrage cycles with ${String.format("%.2f", stockResult.quantumSpeedupFactor)}x speedup over classical Nelder-Mead simplex.",
                                fontSize = 11.sp,
                                color = TextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
