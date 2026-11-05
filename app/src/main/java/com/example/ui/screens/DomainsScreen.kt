package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

private val SuccessGreen = Color(0xFF10B981)
private val AlertRed = Color(0xFFEF4444)

/**
 * DomainsScreen:
 * 1. 🧬 Cancer Oncology & BSU-Alpha Digital Twin (Test 9 resistance, Test 7 GBM cure, Test 10 tri-therapy)
 * 2. 🧪 Endometriosis Multi-Target VQE Discovery (5 targets across 5 IBM QPUs, 40Q GHZ, 10 Codex Transport Lemmas)
 * 3. 📈 Stock Markets & Financial QAOA Optimization
 */
@Composable
fun DomainsScreen(
    viewModel: MainViewModel,
    onNavigateToCircuit: () -> Unit = {}
) {
    val cancerResult by viewModel.cancerTestResult.collectAsState()
    val endoResult by viewModel.endometriosisResult.collectAsState()
    val codexLemmas = viewModel.codexLemmas
    val stockResult by viewModel.stockResult.collectAsState()

    var selectedDomainTab by remember { mutableStateOf(0) } // 0: Cancer Oncology, 1: Endometriosis & Multi-Target, 2: Financial Markets
    var selectedTestId by remember { mutableStateOf("TEST_9") }
    var expandedLemmaId by remember { mutableStateOf<Int?>(null) }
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
                selectedTabIndex = selectedDomainTab,
                containerColor = PanelDark,
                contentColor = QuantumCyan,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedDomainTab]),
                        color = QuantumCyan
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, PanelBorder, RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedDomainTab == 0,
                    onClick = { selectedDomainTab = 0 },
                    text = { Text("🧬 Cancer Oncology", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedDomainTab == 1,
                    onClick = { selectedDomainTab = 1 },
                    text = { Text("🧪 Endometriosis VQE", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedDomainTab == 2,
                    onClick = { selectedDomainTab = 2 },
                    text = { Text("📈 Stock QAOA", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // TAB 0: CANCER ONCOLOGY & BSU-ALPHA DIGITAL TWIN
        if (selectedDomainTab == 0) {
            // Patient Digital Twin Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("patient_digital_twin_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = BorderStroke(1.dp, QuantumCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "13TH CHAMBER BSU-ALPHA DIGITAL TWIN",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                                Text(
                                    text = "Subject: ${cancerResult.patientProfile.subjectId}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(QuantumCyan.copy(alpha = 0.15f))
                                    .border(1.dp, QuantumCyan, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cancerResult.patientProfile.profile,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = QuantumCyan
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Age: ${cancerResult.patientProfile.age}yo ${cancerResult.patientProfile.gender} • Mass: ${cancerResult.patientProfile.primaryTumorMassCm} cm • BP: ${cancerResult.patientProfile.bloodPressureMmHg}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = PanelBorder)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Biomarker Readouts
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hemodynamics IFP", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    "${cancerResult.patientProfile.interstitialPressureMmHg} mmHg",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumAmber
                                )
                                Text(
                                    "Elevated (washout)",
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("CYP3A4 State", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    "Hyper-Degrade",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AlertRed
                                )
                                Text(
                                    cancerResult.patientProfile.cyp3a4MetabolicState,
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Immune / WBC", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    "${cancerResult.patientProfile.wbcCount} x10⁹/L",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AlertRed
                                )
                                Text(
                                    "Neutrophils: ${cancerResult.patientProfile.neutrophilPercent.toInt()}%",
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Test Selector Chips
            item {
                Text(
                    text = "SELECT QUANTUM ONCOLOGY EXPERIMENT",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTestId == "TEST_9",
                        onClick = {
                            selectedTestId = "TEST_9"
                            viewModel.runCancerDrugSimulation("TEST_9")
                        },
                        label = { Text("Test 9: Torino Resistance", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlertRed.copy(alpha = 0.25f),
                            selectedLabelColor = AlertRed
                        ),
                        modifier = Modifier.testTag("chip_test_9")
                    )
                    FilterChip(
                        selected = selectedTestId == "TEST_7",
                        onClick = {
                            selectedTestId = "TEST_7"
                            viewModel.runCancerDrugSimulation("TEST_7")
                        },
                        label = { Text("Test 7: GBM Cure (37.4%)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SuccessGreen.copy(alpha = 0.25f),
                            selectedLabelColor = SuccessGreen
                        ),
                        modifier = Modifier.testTag("chip_test_7")
                    )
                    FilterChip(
                        selected = selectedTestId == "TEST_10",
                        onClick = {
                            selectedTestId = "TEST_10"
                            viewModel.runCancerDrugSimulation("TEST_10")
                        },
                        label = { Text("Test 10: Tri-Therapy", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuantumCyan.copy(alpha = 0.25f),
                            selectedLabelColor = QuantumCyan
                        ),
                        modifier = Modifier.testTag("chip_test_10")
                    )
                }
            }

            // Test Execution & Telemetry Results Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("cancer_results_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cancerResult.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${cancerResult.hardwareBackend} • Job: ${cancerResult.jobId}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = QuantumCyan
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when (cancerResult.efficacyClassification) {
                                            "VIABLE CURE (>35%)", "VIABLE_CURE", "HIGH_EFFICACY", "OPTIMIZED RESPONSE" -> SuccessGreen.copy(alpha = 0.2f)
                                            "MODERATE" -> QuantumAmber.copy(alpha = 0.2f)
                                            else -> AlertRed.copy(alpha = 0.2f)
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cancerResult.efficacyClassification,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (cancerResult.efficacyClassification) {
                                        "VIABLE CURE (>35%)", "VIABLE_CURE", "HIGH_EFFICACY", "OPTIMIZED RESPONSE" -> SuccessGreen
                                        "MODERATE" -> QuantumAmber
                                        else -> AlertRed
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // GEL Score Gauge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("13th Chamber GEL Score:", fontSize = 12.sp, color = TextPrimary)
                            Text(
                                text = String.format("%.2f%%", cancerResult.gelScorePercent),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    cancerResult.gelScorePercent >= 35.0 -> SuccessGreen
                                    cancerResult.gelScorePercent >= 15.0 -> QuantumAmber
                                    else -> AlertRed
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (cancerResult.gelScorePercent / 100f).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = when {
                                cancerResult.gelScorePercent >= 35.0 -> SuccessGreen
                                cancerResult.gelScorePercent >= 15.0 -> QuantumAmber
                                else -> AlertRed
                            },
                            trackColor = PanelBorder
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Dominant Eigenstate
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Dominant Measured State:",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Text(
                                "|${cancerResult.dominantBitstring}⟩ (${cancerResult.dominantStateCounts}/${cancerResult.totalShots} shots)",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuantumCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = PanelBorder)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Decoded Biological Domains
                        Text(
                            text = "PHYSIOLOGICAL DOMAIN DECODING",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        for (domain in cancerResult.decodedDomains) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChipBackground)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "${domain.domainName} (${domain.qubitIndices})",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuantumIndigo
                                        )
                                        Text(
                                            "|${domain.measuredBitstring}⟩ -> ${domain.physiologicalFinding}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (domain.isEfficacious) SuccessGreen else AlertRed
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        domain.mechanisticInterpretation,
                                        fontSize = 10.sp,
                                        color = TextMuted,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        "Action: ${domain.clinicalRecommendation}",
                                        fontSize = 9.sp,
                                        color = QuantumCyan
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Treatment Prognosis: ${cancerResult.treatmentPrognosis}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Recommendation: ${cancerResult.nextStepRecommendation}",
                            fontSize = 10.sp,
                            color = QuantumCyan
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Button to load circuit into CircuitLabScreen
                        Button(
                            onClick = {
                                val preset = when (selectedTestId) {
                                    "TEST_7" -> "cancer_test7"
                                    "TEST_10" -> "cancer_test10"
                                    else -> "cancer_test9"
                                }
                                viewModel.setPresetCircuit(preset)
                                onNavigateToCircuit()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumIndigo),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("btn_load_cancer_circuit")
                        ) {
                            Text("⚡ Open 5Q Circuit in Quantum Lab", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // TAB 1: ENDOMETRIOSIS MULTI-TARGET VQE DISCOVERY & CODEX LEMMAS
        if (selectedDomainTab == 1) {
            // Endometriosis Multi-QPU Network Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("endo_overview_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "NON-HORMONAL MULTI-TARGET DISCOVERY",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                                Text(
                                    text = "Endometriosis 40-Qubit GHZ Coordinated Network",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SuccessGreen.copy(alpha = 0.15f))
                                    .border(1.dp, SuccessGreen, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "5 IBM QPUs",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Targeting 190M women affected globally with non-hormonal multi-target molecular inhibitors, preserving fertility while halting lesion growth and neurovascular invasion.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = PanelBorder)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Bell Inequality Verification
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("CHSH Bell Score", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    "S = ${endoResult.chshBellTestScore}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                            }
                            Column {
                                Text("Significance", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    "${endoResult.chshSigmaSignificance}σ violation",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                            Column {
                                Text("Gate Fidelity", fontSize = 10.sp, color = TextMuted)
                                Text(
                                    "${endoResult.gateFidelityPercent}%",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumIndigo
                                )
                            }
                        }
                    }
                }
            }

            // 5 Molecular Targets
            item {
                Text(
                    text = "TARGET PROTEIN PROFILES & QPU ALLOCATION",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuantumCyan
                )
                Spacer(modifier = Modifier.height(6.dp))

                for (target in endoResult.targets) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = PanelDark),
                        border = BorderStroke(1.dp, PanelBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${target.symbol} • ${target.name}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    target.assignedHardwareBackend,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = QuantumCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                target.biologicalFunction,
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Simulated Affinity: ${target.simulatedAffinityUm} μM",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = SuccessGreen
                                )
                                Text(
                                    "Speedup: ${target.classicalSpeedupFactor.toInt()}x",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = QuantumAmber
                                )
                            }
                        }
                    }
                }
            }

            // Validated Lead Compounds Table
            item {
                Text(
                    text = "VALIDATED LEAD CANDIDATES (15 SCREENED / 3 VALIDATED)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuantumCyan
                )
                Spacer(modifier = Modifier.height(6.dp))

                for (lead in endoResult.leadCandidates) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelDark)
                            .border(1.dp, PanelBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    lead.candidateCode,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuantumCyan
                                )
                                Text(
                                    "Ki = ${lead.bindingAffinityUm} μM",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                            Text(
                                "Target: ${lead.primaryTarget} • Selectivity: ${lead.selectivityFold}x",
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Chemical: ${lead.chemicalName} • MW: ${lead.molecularWeightGmol} g/mol • LogP: ${lead.logP}",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "CHSH Score: S=${lead.chshValidationScore} • FDA IND Candidate: ${if (lead.isFdaIndCandidate) "YES" else "NO"}",
                                fontSize = 10.sp,
                                color = QuantumIndigo
                            )
                        }
                    }
                }
            }

            // Universal Codex Navier-Stokes & Fluid Transport Lemmas Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = BorderStroke(1.dp, QuantumIndigo.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "UNIVERSAL CODEX FLUID TRANSPORT LEMMAS (10 RIGOROUS LEMMAS)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumIndigo
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Linking Quantum Eigenstates, Jones Polynomials, and π-Digits to Navier-Stokes Microvascular Convection & Enstrophy Bounds.",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        for (lemma in codexLemmas) {
                            val isExpanded = expandedLemmaId == lemma.lemmaNumber
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChipBackground)
                                    .clickable {
                                        expandedLemmaId = if (isExpanded) null else lemma.lemmaNumber
                                    }
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "Lemma ${lemma.lemmaNumber}: ${lemma.name}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuantumCyan
                                        )
                                        Text(
                                            if (isExpanded) "▲" else "▼",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        lemma.mathematicalFormula,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = QuantumAmber
                                    )

                                    if (isExpanded) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Codex: ${lemma.codexInnovation}",
                                            fontSize = 10.sp,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Biological Navier-Stokes: ${lemma.biologicalNavierStokesApplication}",
                                            fontSize = 10.sp,
                                            color = TextMuted
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Drug Delivery Impact: ${lemma.drugDeliveryImpact}",
                                            fontSize = 10.sp,
                                            color = SuccessGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Button to load Endometriosis Multi-Target Circuit
            item {
                Button(
                    onClick = {
                        viewModel.setPresetCircuit("endo_hsd17b1")
                        onNavigateToCircuit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("btn_load_endo_circuit")
                ) {
                    Text("⚡ Open HSD17B1 16Q VQE in Quantum Lab", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpaceBlack)
                }
            }
        }

        // TAB 2: FINANCIAL MARKETS & STOCK QAOA
        if (selectedDomainTab == 2) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("financial_config_card"),
                    colors = CardDefaults.cardColors(containerColor = PanelDark),
                    border = BorderStroke(1.dp, PanelBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "QAOA PORTFOLIO OPTIMIZATION",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuantumCyan
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Variational Quantum Eigensolver mapping Markowitz mean-variance portfolio allocation to an Ising spin glass Hamiltonian: H = -Σ μ_i σ_i^z + γ Σ σ_{ij} σ_i^z σ_j^z.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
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
                    border = BorderStroke(1.dp, PanelBorder),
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
