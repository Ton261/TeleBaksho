package com.drdisagree.teledrive.presentation.vault

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.io.encoding.Base64

internal object VaultCrypto {

    private const val SALT_BYTES = 16
    private const val LEGACY_ITERATIONS = 65_536
    private const val ITERATIONS = 310_000
    private const val KEY_LENGTH_BITS = 256
    private const val V2_PREFIX = "v2:"

    private val random = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        random.nextBytes(bytes)
        return Base64.encode(bytes)
    }

    fun hashPassword(password: String, salt: String): String {
        val derived = derive(password, salt, ITERATIONS) ?: return ""
        return "$V2_PREFIX$ITERATIONS:$derived"
    }

    fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
        if (password.isEmpty() || salt.isEmpty() || expectedHash.isEmpty()) return false
        val (iterations, expectedDerived) = parseStoredHash(expectedHash) ?: return false
        val actual = derive(password, salt, iterations) ?: return false
        return MessageDigest.isEqual(actual.toByteArray(), expectedDerived.toByteArray())
    }

    fun needsUpgrade(storedHash: String): Boolean = !storedHash.startsWith(V2_PREFIX)

    private fun parseStoredHash(stored: String): Pair<Int, String>? {
        if (!stored.startsWith(V2_PREFIX)) {
            return LEGACY_ITERATIONS to stored
        }
        val body = stored.removePrefix(V2_PREFIX)
        val sep = body.indexOf(':')
        if (sep <= 0) return null
        val iterations = body.substring(0, sep).toIntOrNull() ?: return null
        if (iterations !in 10_000..10_000_000) return null
        return iterations to body.substring(sep + 1)
    }

    private fun derive(password: String, salt: String, iterations: Int): String? {
        val saltBytes = runCatching { Base64.decode(salt) }.getOrNull() ?: return null
        val spec = PBEKeySpec(password.toCharArray(), saltBytes, iterations, KEY_LENGTH_BITS)
        return try {
            val encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
            Base64.encode(encoded)
        } finally {
            spec.clearPassword()
        }
    }

    fun generateOtp(): String = (random.nextInt(900_000) + 100_000).toString()
}
