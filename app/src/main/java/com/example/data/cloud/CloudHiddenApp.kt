package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest

enum class HideProtectionMode(val wireValue: String, val displayLabel: String) {
    PRIVATE_LAUNCHER("PRIVATE_LAUNCHER", "Lanzador Privado"),
    OEM_NATIVE("OEM_NATIVE", "Ocultación OEM"),
    VAULT_ONLY("VAULT_ONLY", "Espacio Privado con PIN");

    companion object {
        fun fromWireValue(raw: String?): HideProtectionMode {
            return entries.firstOrNull { it.wireValue == raw } ?: VAULT_ONLY
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CloudHiddenApp(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageName: String = "",
    val appName: String = "",
    val categoryLabel: String = "General",
    val pinned: Boolean = false,
    val hideMode: String = HideProtectionMode.VAULT_ONLY.wireValue,
    val deviceBrand: String = "",
    val launchCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun protectionMode(): HideProtectionMode = HideProtectionMode.fromWireValue(hideMode)
}

fun toSafeFirestoreDocId(packageName: String): String {
    val sanitized = packageName
        .trim()
        .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        .trim('_')
        .ifBlank { "app" }

    if (sanitized.length <= 120) {
        return sanitized
    }

    val digest = MessageDigest.getInstance("SHA-256")
        .digest(packageName.toByteArray(Charsets.UTF_8))
        .take(8)
        .joinToString("") { "%02x".format(it) }
    return "${sanitized.take(100)}_$digest"
}
