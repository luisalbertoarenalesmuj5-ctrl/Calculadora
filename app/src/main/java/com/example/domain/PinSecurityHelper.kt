package com.example.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PinSecurityHelper {

    private const val SALT_BYTES = 16
    private const val HASH_ITERATIONS = 5000

    data class SaltedHash(
        val hashBase64: String,
        val saltBase64: String
    )

    fun isValidPinFormat(pin: String): Boolean {
        return pin.length in 4..8 && pin.all { it.isDigit() }
    }

    fun isValidBackupPassword(password: String): Boolean {
        return password.trim().length >= 4
    }

    fun hashSecret(secret: String): SaltedHash {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = computeIteratedHash(secret.toByteArray(Charsets.UTF_8), salt)
        return SaltedHash(
            hashBase64 = Base64.getEncoder().encodeToString(hash),
            saltBase64 = Base64.getEncoder().encodeToString(salt)
        )
    }

    fun verifySecret(candidate: String, storedHashBase64: String, storedSaltBase64: String): Boolean {
        if (storedHashBase64.isBlank() || storedSaltBase64.isBlank()) return false
        return try {
            val salt = Base64.getDecoder().decode(storedSaltBase64)
            val expectedHash = Base64.getDecoder().decode(storedHashBase64)
            val actualHash = computeIteratedHash(candidate.toByteArray(Charsets.UTF_8), salt)
            MessageDigest.isEqual(expectedHash, actualHash)
        } catch (_: Exception) {
            false
        }
    }

    private fun computeIteratedHash(input: ByteArray, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        var current = digest.digest(input)
        repeat(HASH_ITERATIONS - 1) {
            digest.reset()
            digest.update(salt)
            current = digest.digest(current)
        }
        return current
    }
}
