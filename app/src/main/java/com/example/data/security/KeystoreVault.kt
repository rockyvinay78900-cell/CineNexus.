package com.example.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.BuildConfig
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore-backed AES-256-GCM encrypted vault for optional user-supplied credentials.
 * Credentials never leave the device in plain text and are never hardcoded in source code.
 */
class KeystoreVault(context: Context) {

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "cinenexus_vault_aes_key_v1"
        private const val PREFS_NAME = "cinenexus_encrypted_vault"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128

        const val KEY_TMDB_API_KEY = "tmdb_api_key"
        const val KEY_TMDB_READ_TOKEN = "tmdb_read_token"
        const val KEY_USER_GEMINI_KEY = "user_gemini_key"
        const val KEY_USER_GROQ_KEY = "user_groq_key"
    }

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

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

    fun saveSecret(name: String, value: String) {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) {
            prefs.edit().remove(name).apply()
            return
        }
        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(1 + iv.size + encrypted.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(encrypted, 0, combined, 1 + iv.size, encrypted.size)
            val encoded = Base64.encodeToString(combined, Base64.NO_WRAP)
            prefs.edit().putString(name, encoded).apply()
        }
    }

    fun getSecret(name: String): String {
        val encoded = prefs.getString(name, null) ?: return ""
        return runCatching {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            val ivLen = combined[0].toInt() and 0xFF
            val iv = combined.copyOfRange(1, 1 + ivLen)
            val ciphertext = combined.copyOfRange(1 + ivLen, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrDefault("")
    }

    fun clearAllSecrets() {
        prefs.edit().clear().apply()
    }

    fun getEffectiveTmdbApiKey(): String {
        val userKey = getSecret(KEY_TMDB_API_KEY)
        if (userKey.isNotBlank()) return userKey
        val buildKey = runCatching { BuildConfig.TMDB_API_KEY }.getOrDefault("")
        return if (buildKey.isNotBlank() && !buildKey.startsWith("MY_")) buildKey else ""
    }

    fun getEffectiveTmdbReadToken(): String {
        val userToken = getSecret(KEY_TMDB_READ_TOKEN)
        if (userToken.isNotBlank()) return userToken
        val buildToken = runCatching { BuildConfig.TMDB_READ_TOKEN }.getOrDefault("")
        return if (buildToken.isNotBlank() && !buildToken.startsWith("MY_")) buildToken else ""
    }

    fun isTmdbConfigured(): Boolean =
        getEffectiveTmdbReadToken().isNotBlank() || getEffectiveTmdbApiKey().isNotBlank()

    fun getUserGeminiKey(): String = getSecret(KEY_USER_GEMINI_KEY)
    fun getUserGroqKey(): String = getSecret(KEY_USER_GROQ_KEY)
}
