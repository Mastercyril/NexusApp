package com.example.nexus

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Stores the Nexus API key and the brain toggle. The key is never hardcoded
 * and is not written to logs.
 */
class NexusCredentialStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences? by lazy { openEncrypted() }

    fun getKey(): String = prefs?.getString(KEY_API, "").orEmpty()

    fun setKey(value: String) {
        prefs?.edit()?.putString(KEY_API, value.trim())?.apply()
    }

    /**
     * The Nexus brain is on unless the user turns it off, so chat goes to the
     * live Nexus backend by default. If encrypted storage cannot be opened the
     * brain still stays on, because the live chat endpoint needs no key.
     */
    fun isBrainEnabled(): Boolean = prefs?.getBoolean(KEY_BRAIN, true) ?: true

    fun setBrainEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_BRAIN, enabled)?.apply()
    }

    private fun openEncrypted(): SharedPreferences? {
        return try {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                appContext,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Throwable) {
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "nexus_secure_prefs"
        private const val KEY_API = "nexus_api_key"
        private const val KEY_BRAIN = "nexus_brain"
    }
}
