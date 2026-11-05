package com.example.memory

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * UserMemoryRepository: Coordinates multi-user identity, long-term memory retrieval,
 * autonomous memory extraction from conversational turns, and seed data initialization.
 */
class UserMemoryRepository(
    private val dao: UserMemoryDao,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    val allProfiles: Flow<List<UserProfileEntity>> = dao.getAllProfiles()
    val activeProfile: Flow<UserProfileEntity?> = dao.getActiveProfile()

    private val _activeUserId = MutableStateFlow("user_lead_joseph")
    val activeUserId: StateFlow<String> = _activeUserId.asStateFlow()
    private val seedMutex = Mutex()

    init {
        scope.launch {
            ensureInitialSeedData()
        }
    }

    suspend fun ensureInitialSeedData() = seedMutex.withLock { withContext(Dispatchers.IO) {
        if (dao.getProfileCount() == 0) {
            // Seed Profile 1: 13th Chamber Lead Architect
            val leadUser = UserProfileEntity(
                userId = "user_lead_joseph",
                displayName = "Dr. Joseph Dougherty",
                roleOrTitle = "13th Chamber LLC · Chief Quantum Architect",
                avatarColorHex = "#00E5FF",
                preferredBackend = "IBM Brisbane (127Q)",
                bioNotes = "Founder & Architect of 13th Chamber full stack: QSAM, ESCORT, SCORE, ARQQ, QEL, Q-Tokens, and Q-Link.",
                isActive = true
            )
            dao.insertProfile(leadUser)

            // Initial Long-term memories for Lead Architect
            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_1",
                    userId = leadUser.userId,
                    category = MemoryCategory.PREFERENCE.name,
                    title = "13th Chamber Proprietary Stack Preference",
                    content = "Prioritizes 13th Chamber proprietary operations: QSAM circuit compilation, ESCORT decoherence telemetry, and SCORE R18 release gate computation.",
                    tags = "qsam, escort, score, r18, proprietary",
                    qasScore = 0.985,
                    source = "USER_DIRECT"
                )
            )
            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_2",
                    userId = leadUser.userId,
                    category = MemoryCategory.CIRCUIT_EXPERIMENT.name,
                    title = "ARQQ Resonant Qubit 4-Qubit GHZ Run",
                    content = "Entangled 4 qubits (|0000⟩ + |1111⟩)/√2 using ARQQ parametric resonance tuning. Achieved 99.4% state fidelity on IBM Brisbane QPU.",
                    tags = "arqq, ghz, fidelity, brisbane, circuit",
                    qasScore = 0.978,
                    source = "CIRCUIT_LAB"
                )
            )
            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_3",
                    userId = leadUser.userId,
                    category = MemoryCategory.RESEARCH_NOTE.name,
                    title = "QEL (Quantum Entanglement Logic) Invariant",
                    content = "Verified QEL expression ENTANGLE(q0, q1) preserves Bell basis parity under ESCORT readout mitigation matrix inversion.",
                    tags = "qel, escort, entanglement, parity",
                    qasScore = 0.962,
                    source = "USER_DIRECT"
                )
            )
            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_4",
                    userId = leadUser.userId,
                    category = MemoryCategory.CIRCUIT_EXPERIMENT.name,
                    title = "IBM Torino 348x Error Suppression (Job d5087lkgk3fc73avo340)",
                    content = "Verified 348x bin ratio on ibm_torino (Heron r2 133Q) with 6-barrier SCORE protocol. 700 counts in |000> vs 2 in |101>, RX critical 0.7071, proprietary RZ 1.8653 rad.",
                    tags = "torino, 348x, d5087, score, error_mitigation",
                    qasScore = 0.994,
                    source = "HARDWARE_BRIDGE"
                )
            )
            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_5",
                    userId = leadUser.userId,
                    category = MemoryCategory.CIRCUIT_EXPERIMENT.name,
                    title = "IBM Torino 481x Speedup & Aspirin-COX2 (Job d529rnfp3tbc73ala52g)",
                    content = "Achieved 481x speedup (Job d529jognsj9s73avoadg) and simulated Aspirin-COX2 6-qubit pathway on Torino with optimal binding state |010001> at 100 counts (9.77%).",
                    tags = "torino, 481x, aspirin, cox2, d529r, molecular",
                    qasScore = 0.991,
                    source = "HARDWARE_BRIDGE"
                )
            )
            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_6",
                    userId = leadUser.userId,
                    category = MemoryCategory.FACTUAL.name,
                    title = "Universal Codex & Pi-Codex 1–9 Constants",
                    content = "PHI=1.618034, PI_CODEX=5.083204, CODEX_SCALING=535.49, FIB_DAMP=0.4472, UC=2.26e-4, FRB=16.35d, Schumann=7.83Hz. QSAM Newtonian kernel: g=1/(w^2+0.1).",
                    tags = "universal_codex, pi_codex, phi, fib_damp, uc, qsam",
                    qasScore = 0.998,
                    source = "USER_DIRECT"
                )
            )

            // Seed Profile 2: Bio & Chemical Quantum Researcher
            val bioUser = UserProfileEntity(
                userId = "user_bio_alice",
                displayName = "Dr. Alice V.",
                roleOrTitle = "Quantum Biomolecular Lead",
                avatarColorHex = "#39FF14",
                preferredBackend = "Google Willow (105Q)",
                bioNotes = "Specializes in VQE molecular Hamiltonian ground state and DNA proton tunneling simulations.",
                isActive = false
            )
            dao.insertProfile(bioUser)

            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_bio_1",
                    userId = bioUser.userId,
                    category = MemoryCategory.RESEARCH_NOTE.name,
                    title = "H2 & LiH Molecular Bond Dissociation",
                    content = "Investigating H2 at 0.7414 Å with ground state energy -1.1373 Hartree. Observed low proton tunneling probability across hydrogen bonds.",
                    tags = "vqe, h2, lih, molecule, bio",
                    qasScore = 0.945,
                    source = "USER_DIRECT"
                )
            )

            // Seed Profile 3: Quantitative Markets Trader
            val traderUser = UserProfileEntity(
                userId = "user_quant_marcus",
                displayName = "Marcus Vance",
                roleOrTitle = "Quantitative Arbitrage Director",
                avatarColorHex = "#FF007F",
                preferredBackend = "CTRL-C Simulator (64Q)",
                bioNotes = "Solves multi-asset Markowitz allocation via Quantum Approximate Optimization Algorithm (QAOA).",
                isActive = false
            )
            dao.insertProfile(traderUser)

            dao.insertMemory(
                LongTermMemoryEntity(
                    memoryId = "mem_trade_1",
                    userId = traderUser.userId,
                    category = MemoryCategory.PREFERENCE.name,
                    title = "QAOA Risk Aversion Calibration",
                    content = "Sets QAOA risk penalty λ=0.5 for equities and crypto basket. Observed 3.82x speedup over classical Nelder-Mead simplex.",
                    tags = "qaoa, stock, finance, sharpe, portfolio",
                    qasScore = 0.938,
                    source = "USER_DIRECT"
                )
            )
        }

        // Initialize active user id
        val active = dao.getActiveProfileOnce()
        if (active != null) {
            _activeUserId.value = active.userId
        }
    }
    }

    fun getMemoriesForUser(userId: String): Flow<List<LongTermMemoryEntity>> {
        return dao.getMemoriesForUser(userId)
    }

    fun searchMemories(userId: String, query: String): Flow<List<LongTermMemoryEntity>> {
        return dao.searchMemories(userId, query)
    }

    suspend fun switchActiveUser(userId: String) = withContext(Dispatchers.IO) {
        dao.switchActiveUser(userId)
        _activeUserId.value = userId
    }

    suspend fun createProfile(
        displayName: String,
        roleOrTitle: String,
        avatarColorHex: String,
        preferredBackend: String = "IBM Brisbane"
    ): UserProfileEntity = withContext(Dispatchers.IO) {
        val newId = "user_" + UUID.randomUUID().toString().take(8)
        val profile = UserProfileEntity(
            userId = newId,
            displayName = displayName,
            roleOrTitle = roleOrTitle,
            avatarColorHex = avatarColorHex,
            preferredBackend = preferredBackend,
            isActive = false
        )
        dao.insertProfile(profile)
        profile
    }

    suspend fun deleteProfile(userId: String) = withContext(Dispatchers.IO) {
        dao.deleteProfile(userId)
        // If the active profile was deleted, pick the first available
        val remaining = dao.getAllProfilesList()
        if (remaining.isNotEmpty() && _activeUserId.value == userId) {
            switchActiveUser(remaining.first().userId)
        }
    }

    suspend fun activeProfileOnce(): UserProfileEntity? = withContext(Dispatchers.IO) {
        dao.getActiveProfileOnce()
    }

    suspend fun listMemories(userId: String): List<LongTermMemoryEntity> = withContext(Dispatchers.IO) {
        dao.getMemoriesForUserList(userId)
    }

    suspend fun markMemorySynced(memoryId: String, remoteId: String?, syncedAt: Long) = withContext(Dispatchers.IO) {
        dao.markMemorySynced(memoryId, remoteId, syncedAt)
    }

    suspend fun upsertMemories(memories: List<LongTermMemoryEntity>) = withContext(Dispatchers.IO) {
        for (memory in memories) dao.insertMemory(memory)
    }

    /**
     * Persists one RAG piece for the active user. `category` is the sync kind
     * `fact`, `title` is the file name, and a null `remoteId` marks it unsynced.
     */
    suspend fun storeFactPiece(
        userId: String,
        topic: String,
        content: String,
        typeTag: String
    ): LongTermMemoryEntity = withContext(Dispatchers.IO) {
        val tag = typeTag.lowercase().trim().ifBlank { "file" }
        val memory = LongTermMemoryEntity(
            memoryId = "mem_" + UUID.randomUUID().toString().take(8),
            userId = userId,
            category = "fact",
            title = topic.trim().ifBlank { "upload" },
            content = content,
            tags = listOf("rag", tag).distinct().joinToString(","),
            qasScore = 0.9,
            source = "EVOLUTION_RAG",
            createdAt = System.currentTimeMillis(),
            remoteId = null,
            syncedAt = null
        )
        dao.insertMemory(memory)
        memory
    }

    suspend fun storeMemory(
        userId: String,
        category: MemoryCategory,
        title: String,
        content: String,
        tags: String = "",
        qasScore: Double = 0.95,
        source: String = "USER_DIRECT"
    ): LongTermMemoryEntity = withContext(Dispatchers.IO) {
        val memory = LongTermMemoryEntity(
            memoryId = "mem_" + UUID.randomUUID().toString().take(8),
            userId = userId,
            category = category.name,
            title = title.trim(),
            content = content.trim(),
            tags = tags.lowercase().trim(),
            qasScore = qasScore,
            source = source,
            createdAt = System.currentTimeMillis()
        )
        dao.insertMemory(memory)
        memory
    }

    suspend fun deleteMemory(memoryId: String) = withContext(Dispatchers.IO) {
        dao.deleteMemory(memoryId)
    }

    suspend fun clearUserMemories(userId: String) = withContext(Dispatchers.IO) {
        dao.clearAllMemoriesForUser(userId)
    }

    /**
     * Query relevant memories for the active user matching query tokens.
     * Computes relevance based on token overlap in title, content, and tags.
     */
    suspend fun queryRelevantMemories(userId: String, query: String, topK: Int = 3): List<LongTermMemoryEntity> = withContext(Dispatchers.IO) {
        val allUserMemories = dao.getMemoriesForUserList(userId)
        if (allUserMemories.isEmpty()) return@withContext emptyList()

        val queryTokens = query.lowercase().split(Regex("[\\s,;.!?:()]+")).filter { it.length > 2 }
        if (queryTokens.isEmpty()) return@withContext allUserMemories.take(topK)

        val phrase = query.trim().lowercase()
        val scored = allUserMemories.map { memory ->
            var score = 0.0
            val textPool = "${memory.title} ${memory.content} ${memory.tags} ${memory.category}".lowercase()
            if (phrase.length > 2 && textPool.contains(phrase)) score += 3.0
            for (tok in queryTokens) {
                if (textPool.contains(tok)) {
                    score += 1.0
                }
            }
            score += memory.qasScore * 0.5
            memory to score
        }.sortedByDescending { it.second }

        val results = scored.filter { it.second > 0.6 }.take(topK).map { it.first }

        // Increment recall count for retrieved memories
        for (m in results) {
            dao.incrementRecall(m.memoryId)
        }

        results
    }

    /**
     * Inspects incoming user prompts to autonomously detect long-term facts or preferences
     * (e.g. "remember that I use Google Willow", "note that my circuit fidelity goal is 99.9%").
     */
    suspend fun autoExtractMemoryFromPrompt(userText: String, userId: String): LongTermMemoryEntity? {
        val lower = userText.lowercase()
        val extractPatterns = listOf(
            "remember that ",
            "remember this: ",
            "note that ",
            "my preference is ",
            "my favorite backend is ",
            "save note: ",
            "my target is "
        )

        for (pattern in extractPatterns) {
            if (lower.contains(pattern)) {
                val startIndex = lower.indexOf(pattern) + pattern.length
                val statement = userText.substring(startIndex).trim().take(280)
                if (statement.length > 5) {
                    val category = when {
                        statement.contains("circuit") || statement.contains("qubit") || statement.contains("gate") -> MemoryCategory.CIRCUIT_EXPERIMENT
                        statement.contains("prefer") || statement.contains("backend") || statement.contains("favorite") -> MemoryCategory.PREFERENCE
                        statement.contains("vqe") || statement.contains("qaoa") || statement.contains("research") -> MemoryCategory.RESEARCH_NOTE
                        else -> MemoryCategory.FACTUAL
                    }
                    val title = "Extracted: " + statement.take(40) + "..."
                    return storeMemory(
                        userId = userId,
                        category = category,
                        title = title,
                        content = statement,
                        tags = "auto-extracted, long-term",
                        qasScore = 0.94,
                        source = "AI_EXTRACTED"
                    )
                }
            }
        }
        return null
    }

    companion object {
        @Volatile
        private var INSTANCE: UserMemoryRepository? = null

        fun getInstance(context: Context): UserMemoryRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getInstance(context)
                val repo = UserMemoryRepository(db.userMemoryDao())
                INSTANCE = repo
                repo
            }
        }
    }
}
