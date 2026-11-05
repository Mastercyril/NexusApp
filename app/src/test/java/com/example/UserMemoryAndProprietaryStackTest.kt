package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.example.memory.*
import com.example.nexus.mergeRemoteMemory
import com.example.nexus.memoryToPushJson
import com.example.nexus.parseRemoteMemories
import com.example.quantum.*
import org.json.JSONArray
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

    @Test
    fun testSyncColumnsRoundTrip() = runBlocking {
        repository.ensureInitialSeedData()
        val stored = repository.storeMemory(
            userId = "user_lead_joseph",
            category = MemoryCategory.FACTUAL,
            title = "Nexus sync note",
            content = "Remember the chamber constant",
            tags = "nexus, sync",
            source = "USER_DIRECT"
        )
        assertNull(stored.remoteId)
        repository.markMemorySynced(stored.memoryId, "remote-42", 1_700_000_000_000L)
        val found = repository.listMemories("user_lead_joseph").find { it.memoryId == stored.memoryId }
        assertEquals("remote-42", found?.remoteId)
        assertEquals(1_700_000_000_000L, found?.syncedAt)
    }

    @Test
    fun migrationAddsSyncedAtAndRemoteId() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("migration-sql.db")
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name("migration-sql.db")
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE long_term_memories (
                                memoryId TEXT NOT NULL PRIMARY KEY,
                                userId TEXT NOT NULL,
                                category TEXT NOT NULL,
                                title TEXT NOT NULL,
                                content TEXT NOT NULL,
                                tags TEXT NOT NULL,
                                qasScore REAL NOT NULL,
                                source TEXT NOT NULL,
                                recallCount INTEGER NOT NULL,
                                createdAt INTEGER NOT NULL,
                                lastRecalledAt INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        val db = helper.writableDatabase
        AppDatabase.MIGRATION_1_2.migrate(db)
        val columns = mutableSetOf<String>()
        db.query("PRAGMA table_info(long_term_memories)").use { cursor ->
            while (cursor.moveToNext()) columns.add(cursor.getString(1))
        }
        assertTrue(columns.contains("syncedAt"))
        assertTrue(columns.contains("remoteId"))
        db.close()
        context.deleteDatabase("migration-sql.db")
    }

    @Test
    fun pushAndPullMemoryMappingRoundTrip() {
        val local = LongTermMemoryEntity(
            memoryId = "mem_local",
            userId = "user_lead_joseph",
            category = "FACTUAL",
            title = "Topic",
            content = "A durable summary",
            tags = "alpha, beta"
        )
        val pushed = memoryToPushJson(local)
        assertEquals("mem_local", pushed.getString("client_id"))
        assertEquals("A durable summary", pushed.getString("summary"))
        assertEquals("Topic", pushed.getString("topic"))

        val remote = JSONArray(
            """
            [{
              "id": "srv-1",
              "kind": "FACTUAL",
              "topic": "Topic",
              "summary": "A durable summary",
              "details": "extra",
              "importance": 0.9,
              "tags": ["alpha", "beta"],
              "source": "android",
              "client_ids": ["mem_local"],
              "ts": "2026-01-02T03:04:05Z",
              "updated": "2026-01-02T03:04:05Z"
            }]
            """.trimIndent()
        )
        val parsed = parseRemoteMemories(remote).single()
        val merged = mergeRemoteMemory("user_lead_joseph", local, parsed, 99L)
        assertEquals("mem_local", merged.memoryId)
        assertEquals("srv-1", merged.remoteId)
        assertEquals(99L, merged.syncedAt)
        assertTrue(merged.content.contains("extra"))
    }

    @Test
    fun testRecallFindsIngestedFactPieces() = runBlocking {
        repository.ensureInitialSeedData()
        val stored = repository.storeFactPiece(
            userId = "user_lead_joseph",
            topic = "notes.md",
            content = "The xylophonequantum constant is stored in this rag piece for later recall.",
            typeTag = "zip"
        )
        assertEquals("fact", stored.category)
        assertEquals("notes.md", stored.title)
        assertEquals("rag,zip", stored.tags)
        assertNull(stored.remoteId)
        assertNull(stored.syncedAt)

        val pushed = memoryToPushJson(stored)
        assertEquals("fact", pushed.getString("kind"))
        assertEquals("notes.md", pushed.getString("topic"))
        assertTrue(pushed.getString("summary").contains("xylophonequantum"))

        val recalled = repository.queryRelevantMemories("user_lead_joseph", "what is xylophonequantum", 3)
        assertTrue(recalled.any { it.memoryId == stored.memoryId && it.content.contains("xylophonequantum") })
    }
}
