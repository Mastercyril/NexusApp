package com.example.quantum

import kotlin.math.max
import kotlin.math.min

/**
 * QTokenEngine — 13th Chamber LLC Analog Q-Token Encoder.
 * Deterministic, fully local theta-hash tokenization into stable token space.
 * Powers the proprietary owned-kernel leg so QAS (Quantum Alignment Score)
 * is a real mathematically computed value in (0.75, 0.985].
 */
object QTokenEngine {
    private val THETA = intArrayOf(13, 31, 7, 29, 17, 3, 23, 11, 19, 5, 2, 37)

    private fun hash(s: String, seed: Int): Int {
        var h = seed
        for (i in 0 until s.length) {
            h = (h * 31 + s[i].code)
        }
        return h and 0x7FFFFFFF
    }

    /**
     * Encodes raw text into theta-hashed token space.
     * "codex" mode offsets tokens into the codex band (+0x8000).
     */
    fun encode(text: String?, mode: String = "codex"): List<Int> {
        val words = (text ?: "")
            .lowercase()
            .replace(Regex("[^a-z0-9 ]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        if (words.isEmpty()) {
            return listOf(if (mode == "codex") 0x8000 + 42 else 42)
        }

        return words.mapIndexed { i, word ->
            val seed = THETA[i % THETA.size]
            val token = hash(word, seed) % 4096
            if (mode == "codex") token + 0x8000 else token
        }
    }

    /**
     * Computes the Quantum Alignment Score (QAS) in range (0.75, 0.985]:
     * unique-token coverage weighted against token density (saturation ~24 tokens).
     */
    fun computeQAS(tokens: List<Int>): Double {
        if (tokens.isEmpty()) return 0.820
        val uniqueCount = tokens.toSet().size.toDouble()
        val uniqRatio = uniqueCount / tokens.size.toDouble()
        val spread = min(1.0, tokens.size.toDouble() / 24.0)
        val raw = 0.78 + 0.18 * (0.6 * uniqRatio + 0.4 * spread)
        return max(0.75, min(0.985, raw))
    }
}
