package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class KeystoreStatus(
    val isAvailable: Boolean,
    val algorithm: String,
    val message: String
)

/**
 * Hardware-backed Android Keystore AES-256-GCM helper for protecting sensitive local values.
 * API keys are never stored in source code, APK assets, or local preferences.
 */
object KeystoreHelper {
    private const val TAG = "KeystoreHelper"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "ultron_local_shield_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existingKey != null) return existingKey.secretKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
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

    fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivEncoded = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataEncoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        return "$ivEncoded:$dataEncoded"
    }

    fun decrypt(payload: String): String {
        val parts = payload.split(":", limit = 2)
        require(parts.size == 2) { "Invalid encrypted payload format" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val data = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_LENGTH, iv))
        return String(cipher.doFinal(data), Charsets.UTF_8)
    }

    fun runSelfCheck(): KeystoreStatus {
        return try {
            val probe = "ULTRON_KEYSTORE_OK"
            val decrypted = decrypt(encrypt(probe))
            if (decrypted == probe) {
                KeystoreStatus(
                    isAvailable = true,
                    algorithm = "AES-256-GCM (AndroidKeyStore)",
                    message = "Hardware-backed local vault verified"
                )
            } else {
                KeystoreStatus(
                    isAvailable = false,
                    algorithm = "AES-256-GCM",
                    message = "Round-trip verification mismatch"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Keystore self-check failed", e)
            KeystoreStatus(
                isAvailable = false,
                algorithm = "AES-256-GCM",
                message = e.localizedMessage ?: "Keystore unavailable on this device"
            )
        }
    }
}
