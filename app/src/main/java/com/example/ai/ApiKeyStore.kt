package com.example.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed Android Keystore secret storage for user-provided AI API keys.
 *  - Keys are encrypted with AES-256/GCM before touching SharedPreferences.
 *  - Keys are NEVER logged, NEVER stored in DataStore, and NEVER included in backups.
 */
class ApiKeyStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveApiKey(slot: String, rawKey: String) {
        val trimmed = rawKey.trim()
        if (trimmed.isEmpty()) {
            deleteApiKey(slot)
            return
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))
        val encoded = Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        prefs.edit { putString(keyForSlot(slot), encoded) }
    }

    fun getApiKey(slot: String): String {
        val stored = prefs.getString(keyForSlot(slot), null) ?: return ""
        val parts = stored.split(':')
        if (parts.size != 2) return ""
        return runCatching {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrDefault("")
    }

    /** True only when an entry exists AND can actually be decrypted with the current Keystore key. */
    fun hasApiKey(slot: String): Boolean = hasReadableApiKey(slot)

    fun hasReadableApiKey(slot: String): Boolean = getApiKey(slot).isNotBlank()

    /** True when ciphertext exists in prefs but Keystore cannot decrypt it (e.g. after device restore/PIN reset). */
    fun isKeyUnreadable(slot: String): Boolean {
        val raw = prefs.getString(keyForSlot(slot), null)
        return !raw.isNullOrBlank() && getApiKey(slot).isBlank()
    }

    fun getMaskedPreview(slot: String): String {
        val key = getApiKey(slot)
        if (key.isBlank()) return ""
        return if (key.length <= 8) "••••••••"
        else "${key.take(3)}••••••••${key.takeLast(4)}"
    }

    fun deleteApiKey(slot: String) {
        prefs.edit { remove(keyForSlot(slot)) }
    }

    private fun keyForSlot(slot: String): String = "enc_api_key_${slot.lowercase()}"

    private fun getOrCreateSecretKey(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val PREFS_NAME = "rafiq_ai_keystore_vault"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "rafiq_islam_ai_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val SLOT_PRIMARY = "PRIMARY"
        const val SLOT_FALLBACK = "FALLBACK"
    }
}
