package com.example.domain

import java.security.MessageDigest
import java.security.SecureRandom

object PinSecurityHelper {

    private const val SALT_BYTES = 16
    private const val HASH_ITERATIONS = 5000
    private const val BASE64_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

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
            hashBase64 = encodeBase64(hash),
            saltBase64 = encodeBase64(salt)
        )
    }

    fun verifySecret(candidate: String, storedHashBase64: String, storedSaltBase64: String): Boolean {
        if (storedHashBase64.isBlank() || storedSaltBase64.isBlank()) return false
        return try {
            val salt = decodeBase64(storedSaltBase64)
            val expectedHash = decodeBase64(storedHashBase64)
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

    private fun encodeBase64(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val out = StringBuilder(((bytes.size + 2) / 3) * 4)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val hasB1 = i + 1 < bytes.size
            val hasB2 = i + 2 < bytes.size
            val b1 = if (hasB1) bytes[i + 1].toInt() and 0xFF else 0
            val b2 = if (hasB2) bytes[i + 2].toInt() and 0xFF else 0

            val triple = (b0 shl 16) or (b1 shl 8) or b2
            out.append(BASE64_ALPHABET[(triple ushr 18) and 0x3F])
            out.append(BASE64_ALPHABET[(triple ushr 12) and 0x3F])
            out.append(if (hasB1) BASE64_ALPHABET[(triple ushr 6) and 0x3F] else '=')
            out.append(if (hasB2) BASE64_ALPHABET[triple and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    private fun decodeBase64(input: String): ByteArray {
        val clean = input.trim()
        require(clean.length % 4 == 0) { "Invalid Base64 length" }
        if (clean.isEmpty()) return ByteArray(0)

        val padding = clean.takeLastWhile { it == '=' }.length
        val out = ByteArray((clean.length / 4) * 3 - padding)
        var outIndex = 0
        var i = 0
        while (i < clean.length) {
            val c0 = decodeBase64Char(clean[i])
            val c1 = decodeBase64Char(clean[i + 1])
            val c2 = if (clean[i + 2] == '=') 0 else decodeBase64Char(clean[i + 2])
            val c3 = if (clean[i + 3] == '=') 0 else decodeBase64Char(clean[i + 3])

            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            out[outIndex++] = ((triple ushr 16) and 0xFF).toByte()
            if (clean[i + 2] != '=') {
                out[outIndex++] = ((triple ushr 8) and 0xFF).toByte()
            }
            if (clean[i + 3] != '=') {
                out[outIndex++] = (triple and 0xFF).toByte()
            }
            i += 4
        }
        return out
    }

    private fun decodeBase64Char(ch: Char): Int {
        val idx = BASE64_ALPHABET.indexOf(ch)
        require(idx >= 0) { "Invalid Base64 character: $ch" }
        return idx
    }
}
