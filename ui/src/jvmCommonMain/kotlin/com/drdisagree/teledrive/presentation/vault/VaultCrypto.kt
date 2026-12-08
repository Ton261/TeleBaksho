package com.drdisagree.teledrive.presentation.vault

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.io.encoding.Base64

internal object VaultCrypto {

    private const val SALT_BYTES = 16
    private const val ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256

    private val random = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        random.nextBytes(bytes)
        return Base64.encode(bytes)
    }

    fun hashPassword(password: String, salt: String): String {
        val saltBytes = runCatching { Base64.decode(salt) }.getOrNull() ?: return ""
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
            Base64.encode(encoded)
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
        if (password.isEmpty() || salt.isEmpty() || expectedHash.isEmpty()) return false
        val actual = hashPassword(password, salt)
        if (actual.isEmpty()) return false
        return MessageDigest.isEqual(actual.toByteArray(), expectedHash.toByteArray())
    }

    fun generateOtp(): String = (random.nextInt(900_000) + 100_000).toString()
}
