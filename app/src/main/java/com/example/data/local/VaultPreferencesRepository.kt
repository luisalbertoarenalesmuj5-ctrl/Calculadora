package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.PinSecurityHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.vaultDataStore: DataStore<Preferences> by preferencesDataStore(name = "vault_security_prefs")

data class VaultSecurityState(
    val isPinConfigured: Boolean = false,
    val hasBackupPassword: Boolean = false,
    val pinLength: Int = 4,
    val autoLockOnBackground: Boolean = true,
    val hasSeenPrivacyIntro: Boolean = false,
    val hideFromRecents: Boolean = false,
    val blockScreenshotsInVault: Boolean = true
)

class VaultPreferencesRepository(private val context: Context) {

    private object Keys {
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_LENGTH = intPreferencesKey("pin_length")
        val BACKUP_HASH = stringPreferencesKey("backup_hash")
        val BACKUP_SALT = stringPreferencesKey("backup_salt")
        val AUTO_LOCK_BG = booleanPreferencesKey("auto_lock_bg")
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_intro")
        val HIDE_FROM_RECENTS = booleanPreferencesKey("hide_from_recents")
        val BLOCK_SCREENSHOTS = booleanPreferencesKey("block_screenshots_vault")
    }

    val securityState: Flow<VaultSecurityState> = context.vaultDataStore.data.map { prefs ->
        val pinHash = prefs[Keys.PIN_HASH].orEmpty()
        val backupHash = prefs[Keys.BACKUP_HASH].orEmpty()
        VaultSecurityState(
            isPinConfigured = pinHash.isNotBlank(),
            hasBackupPassword = backupHash.isNotBlank(),
            pinLength = prefs[Keys.PIN_LENGTH] ?: 4,
            autoLockOnBackground = prefs[Keys.AUTO_LOCK_BG] ?: true,
            hasSeenPrivacyIntro = prefs[Keys.HAS_SEEN_INTRO] ?: false,
            hideFromRecents = prefs[Keys.HIDE_FROM_RECENTS] ?: false,
            blockScreenshotsInVault = prefs[Keys.BLOCK_SCREENSHOTS] ?: true
        )
    }

    suspend fun saveNewPin(pin: String) {
        val hashed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            PinSecurityHelper.hashSecret(pin)
        }
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = hashed.hashBase64
            prefs[Keys.PIN_SALT] = hashed.saltBase64
            prefs[Keys.PIN_LENGTH] = pin.length
            prefs[Keys.HAS_SEEN_INTRO] = true
        }
    }

    suspend fun verifyPin(candidatePin: String): Boolean {
        val prefs = context.vaultDataStore.data.first()
        val hash = prefs[Keys.PIN_HASH].orEmpty()
        val salt = prefs[Keys.PIN_SALT].orEmpty()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            PinSecurityHelper.verifySecret(candidatePin, hash, salt)
        }
    }

    suspend fun saveBackupPassword(password: String) {
        val hashed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            PinSecurityHelper.hashSecret(password.trim())
        }
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.BACKUP_HASH] = hashed.hashBase64
            prefs[Keys.BACKUP_SALT] = hashed.saltBase64
        }
    }

    suspend fun verifyBackupPassword(candidate: String): Boolean {
        val prefs = context.vaultDataStore.data.first()
        val hash = prefs[Keys.BACKUP_HASH].orEmpty()
        val salt = prefs[Keys.BACKUP_SALT].orEmpty()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            PinSecurityHelper.verifySecret(candidate.trim(), hash, salt)
        }
    }

    suspend fun clearPinAndBackup() {
        context.vaultDataStore.edit { prefs ->
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.PIN_SALT)
            prefs.remove(Keys.PIN_LENGTH)
            prefs.remove(Keys.BACKUP_HASH)
            prefs.remove(Keys.BACKUP_SALT)
        }
    }

    suspend fun setAutoLockOnBackground(enabled: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.AUTO_LOCK_BG] = enabled
        }
    }

    suspend fun setHideFromRecents(enabled: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.HIDE_FROM_RECENTS] = enabled
        }
    }

    suspend fun setBlockScreenshotsInVault(enabled: Boolean) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.BLOCK_SCREENSHOTS] = enabled
        }
    }

    suspend fun markIntroSeen() {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_INTRO] = true
        }
    }
}
