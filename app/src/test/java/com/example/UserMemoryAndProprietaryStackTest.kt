package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.memory.*
import com.example.quantum.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UserMemoryAndProprietaryStackTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: UserMemoryDao
    private lateinit var repository: UserMemoryRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.userMemoryDao()
        repository = UserMemoryRepository(dao)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testInitialSeedDataAndUserProfiles() = runBlocking {
        repository.ensureInitialSeedData()

        val profiles = dao.getAllProfilesList()
        assertTrue("Should have seeded at least 2 profiles", profiles.size >= 2)

        val lead = profiles.find { it.userId == "user_lead_joseph" }
        assertNotNull(lead)
        assertEquals("Dr. Joseph Dougherty", lead!!.displayName)
        assertTrue(lead.isActive)

        val active = dao.getActiveProfileOnce()
        assertEquals("user_lead_joseph", active?.userId)
    }

    @Test
    fun testUserProfileSwitchingAndIsolatedMemories() = runBlocking {
        repository.ensureInitialSeedData()

        // Create new user profile
        val newUser = repository.createProfile(
            displayName = "Dr. Marcus Bio",
            roleOrTitle = "VQE Specialist",
            avatarColorHex = "#39FF14",
            preferredBackend = "Google Willow (105Q)"
        )
        repository.switchActiveUser(newUser.userId)

        val active = dao.getActiveProfileOnce()
        assertEquals(newUser.userId, active?.userId)

        // Store memory specifically for this user
        repository.storeMemory(
            userId = newUser.userId,
            category = MemoryCategory.PREFERENCE,
            title = "Hamiltonian Mapping",
            content = "Prefers Bravyi-Kitaev transformation for fermion-to-qubit mapping.",
            tags = "vqe, mapping, bk",
            source = "USER_DIRECT"
        )

        val marcusMemories = repository.getMemoriesForUser(newUser.userId).first()
        assertEquals(1, marcusMemories.size)
        assertEquals("Hamiltonian Mapping", marcusMemories[0].title)

        // Switch back to Joseph and verify isolation
        repository.switchActiveUser("user_lead_joseph")
        val josephMemories = repository.getMemoriesForUser("user_lead_joseph").first()
        assertTrue(josephMemories.size >= 3)
        assertFalse(josephMemories.any { it.title == "Hamiltonian Mapping" })
    }

    @Test
    fun testQueryRelevantMemories() = runBlocking {
        repository.ensureInitialSeedData()

        // Query memories relevant to "qsam circuit"
        val retrieved = repository.queryRelevantMemories("user_lead_joseph", "tell me about qsam and escort operations", 2)
        assertTrue("Should retrieve relevant memory items", retrieved.isNotEmpty())
        assertTrue(retrieved.any { it.content.lowercase().contains("qsam") || it.tags.contains("qsam") })
    }

    @Test
    fun testAutoExtractMemoryFromPrompt() = runBlocking {
        repository.ensureInitialSeedData()

        val extracted = repository.autoExtractMemoryFromPrompt(
            "Please remember that my target backend is IBM Brisbane with 0.02 noise damping",
            "user_lead_joseph"
        )

        assertNotNull(extracted)
        assertTrue(extracted!!.content.contains("IBM Brisbane"))
        assertEquals("AI_EXTRACTED", extracted.source)

        val list = dao.getMemoriesForUserList("user_lead_joseph")
        assertTrue(list.any { it.memoryId == extracted.memoryId })
    }

    @Test
    fun test13thChamberProprietaryStackQsamAndQel() {
        val bellGates = listOf(
            AppliedGate("g1", GateType.H, targetQubit = 0),
            AppliedGate("g2", GateType.CNOT, targetQubit = 1, controlQubit = 0),
            AppliedGate("g3", GateType.MEASURE, targetQubit = 0),
            AppliedGate("g4", GateType.MEASURE, targetQubit = 1)
        )

        // QSAM Export
        val qsamCode = ChamberProprietaryStack.toQSAM(bellGates, 4)
        assertTrue(qsamCode.contains("QSAM 1.0"))
        assertTrue(qsamCode.contains("QSAM::H(q=0)"))
        assertTrue(qsamCode.contains("QSAM::ENTANGLE(ctrl=0, target=1)"))

        // QSAM Parse
        val parsedGates = ChamberProprietaryStack.parseQSAM(qsamCode)
        assertEquals(4, parsedGates.size)
        assertEquals(GateType.H, parsedGates[0].type)
        assertEquals(GateType.CNOT, parsedGates[1].type)

        // QEL Compilation
        val qelBell = ChamberProprietaryStack.QEL.compile("BELL_PLUS(q0, q1)")
        assertTrue(qelBell.size >= 2)
        assertEquals(GateType.H, qelBell[0].type)
        assertEquals(GateType.CNOT, qelBell[1].type)

        val qelGhz = ChamberProprietaryStack.QEL.compile("GHZ(q0, q1, q2, q3)")
        assertEquals(8, qelGhz.size)
    }

    @Test
    fun test13thChamberProprietaryStackScoreAndEscort() {
        val gates = listOf(
            AppliedGate("g1", GateType.H, targetQubit = 0),
            AppliedGate("g2", GateType.CNOT, targetQubit = 1, controlQubit = 0)
        )

        // ESCORT Telemetry
        val escort = ChamberProprietaryStack.evaluateEscort(gates, noiseDamping = 0.0)
        assertTrue(escort.coherencePurityRho in 0.65..1.0)
        assertTrue(escort.statePurityPercent in 65.0..100.0)
        assertTrue(escort.operationalStatus.startsWith("ESCORT_"))

        // SCORE R18 Release Gate
        val score = ChamberProprietaryStack.evaluateScore("Universal Codex Q-Token", gates)
        assertTrue(score.qas in 0.75..0.985)
        assertTrue(score.rScore > 0.0)
        assertTrue(score.r18Score > 0.0)
        assertTrue(score.releaseDecision.isNotEmpty())

        // ARQQ Calibration
        val arqq = ChamberProprietaryStack.calibrateArqq(0)
        assertTrue(arqq.resonanceFrequencyGhz in 4.0..8.0)
        assertTrue(arqq.piPulseDurationNs > 0.0)
    }
}
