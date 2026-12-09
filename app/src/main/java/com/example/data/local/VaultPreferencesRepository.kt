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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.vaultDataStore: DataStore<Preferences> by preferencesDataStore(name = "vault_security_prefs")

enum class DrawerBackgroundMode {
    AMOLED,
    PRESET,
    GALLERY
}

enum class DrawerIconSize(val label: String, val iconDp: Int) {
    SMALL("Compacto", 58),
    MEDIUM("Normal", 68),
    LARGE("Grande", 78)
}

enum class DrawerIconShape(val label: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Círculo"),
    ROUNDED_SQUARE("Cuadrado")
}

enum class DrawerClockStyle(val label: String) {
    BOLD_MONO("Digital Mono"),
    MODERN_SANS("Moderno"),
    MINIMAL_LIGHT("Minimalista"),
    PILL_FRAME("Cápsula")
}

data class CustomThemePreset(
    val id: String,
    val name: String,
    val presetWallpaperId: String,
    val accentColorHex: String,
    val clockColorHex: String,
    val surfaceTintHex: String,
    val iconSizeOption: DrawerIconSize,
    val iconShapeOption: DrawerIconShape,
    val clockStyleOption: DrawerClockStyle
)

data class VaultCustomizationState(
    val backgroundMode: DrawerBackgroundMode = DrawerBackgroundMode.AMOLED,
    val presetWallpaperId: String = "amoled",
    val galleryWallpaperPath: String? = null,
    val galleryWallpaperVersion: Long = 0L,
    val accentColorHex: String = "#38BDF8",
    val clockColorHex: String = "#F8FAFC",
    val surfaceTintHex: String = "#111624",
    val iconSizeOption: DrawerIconSize = DrawerIconSize.MEDIUM,
    val iconShapeOption: DrawerIconShape = DrawerIconShape.SQUIRCLE,
    val clockStyleOption: DrawerClockStyle = DrawerClockStyle.MODERN_SANS,
    val savedCustomThemes: List<CustomThemePreset> = emptyList()
)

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

        // Drawer personalization keys
        val BG_MODE = stringPreferencesKey("drawer_bg_mode")
        val PRESET_WALLPAPER_ID = stringPreferencesKey("drawer_preset_wallpaper_id")
        val GALLERY_WALLPAPER_PATH = stringPreferencesKey("drawer_gallery_wallpaper_path")
        val GALLERY_WALLPAPER_VERSION = stringPreferencesKey("drawer_gallery_wallpaper_version")
        val ACCENT_COLOR_HEX = stringPreferencesKey("drawer_accent_color_hex")
        val CLOCK_COLOR_HEX = stringPreferencesKey("drawer_clock_color_hex")
        val SURFACE_TINT_HEX = stringPreferencesKey("drawer_surface_tint_hex")
        val ICON_SIZE = stringPreferencesKey("drawer_icon_size")
        val ICON_SHAPE = stringPreferencesKey("drawer_icon_shape")
        val CLOCK_STYLE = stringPreferencesKey("drawer_clock_style")
        val CUSTOM_THEMES_JSON = stringPreferencesKey("drawer_custom_themes_json")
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

    val customizationState: Flow<VaultCustomizationState> = context.vaultDataStore.data.map { prefs ->
        VaultCustomizationState(
            backgroundMode = runCatching {
                DrawerBackgroundMode.valueOf(prefs[Keys.BG_MODE] ?: DrawerBackgroundMode.AMOLED.name)
            }.getOrDefault(DrawerBackgroundMode.AMOLED),
            presetWallpaperId = prefs[Keys.PRESET_WALLPAPER_ID] ?: "amoled",
            galleryWallpaperPath = prefs[Keys.GALLERY_WALLPAPER_PATH],
            galleryWallpaperVersion = prefs[Keys.GALLERY_WALLPAPER_VERSION]?.toLongOrNull() ?: 0L,
            accentColorHex = prefs[Keys.ACCENT_COLOR_HEX] ?: "#38BDF8",
            clockColorHex = prefs[Keys.CLOCK_COLOR_HEX] ?: "#F8FAFC",
            surfaceTintHex = prefs[Keys.SURFACE_TINT_HEX] ?: "#0B101D",
            iconSizeOption = runCatching {
                DrawerIconSize.valueOf(prefs[Keys.ICON_SIZE] ?: DrawerIconSize.MEDIUM.name)
            }.getOrDefault(DrawerIconSize.MEDIUM),
            iconShapeOption = runCatching {
                DrawerIconShape.valueOf(prefs[Keys.ICON_SHAPE] ?: DrawerIconShape.SQUIRCLE.name)
            }.getOrDefault(DrawerIconShape.SQUIRCLE),
            clockStyleOption = runCatching {
                DrawerClockStyle.valueOf(prefs[Keys.CLOCK_STYLE] ?: DrawerClockStyle.MODERN_SANS.name)
            }.getOrDefault(DrawerClockStyle.MODERN_SANS),
            savedCustomThemes = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON])
        )
    }

    suspend fun saveNewPin(pin: String) {
        val hashed = withContext(Dispatchers.Default) {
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
        return withContext(Dispatchers.Default) {
            PinSecurityHelper.verifySecret(candidatePin, hash, salt)
        }
    }

    suspend fun saveBackupPassword(password: String) {
        val hashed = withContext(Dispatchers.Default) {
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
        return withContext(Dispatchers.Default) {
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
        context.vaultDataStore.edit { prefs -> prefs[Keys.AUTO_LOCK_BG] = enabled }
    }

    suspend fun setHideFromRecents(enabled: Boolean) {
        context.vaultDataStore.edit { prefs -> prefs[Keys.HIDE_FROM_RECENTS] = enabled }
    }

    suspend fun setBlockScreenshotsInVault(enabled: Boolean) {
        context.vaultDataStore.edit { prefs -> prefs[Keys.BLOCK_SCREENSHOTS] = enabled }
    }

    suspend fun markIntroSeen() {
        context.vaultDataStore.edit { prefs -> prefs[Keys.HAS_SEEN_INTRO] = true }
    }

    suspend fun selectPresetBackground(presetId: String) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.PRESET_WALLPAPER_ID] = presetId
            prefs[Keys.BG_MODE] = if (presetId == "amoled") {
                DrawerBackgroundMode.AMOLED.name
            } else {
                DrawerBackgroundMode.PRESET.name
            }
        }
    }

    suspend fun setGalleryWallpaper(localPath: String, version: Long = System.currentTimeMillis()) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.GALLERY_WALLPAPER_PATH] = localPath
            prefs[Keys.GALLERY_WALLPAPER_VERSION] = version.toString()
            prefs[Keys.BG_MODE] = DrawerBackgroundMode.GALLERY.name
        }
    }

    suspend fun clearGalleryWallpaper() {
        context.vaultDataStore.edit { prefs ->
            prefs.remove(Keys.GALLERY_WALLPAPER_PATH)
            prefs[Keys.BG_MODE] = DrawerBackgroundMode.AMOLED.name
            prefs[Keys.PRESET_WALLPAPER_ID] = "amoled"
        }
    }

    suspend fun setDrawerColors(
        accentColorHex: String? = null,
        clockColorHex: String? = null,
        surfaceTintHex: String? = null
    ) {
        context.vaultDataStore.edit { prefs ->
            accentColorHex?.let { prefs[Keys.ACCENT_COLOR_HEX] = it }
            clockColorHex?.let { prefs[Keys.CLOCK_COLOR_HEX] = it }
            surfaceTintHex?.let { prefs[Keys.SURFACE_TINT_HEX] = it }
        }
    }

    suspend fun setIconSize(option: DrawerIconSize) {
        context.vaultDataStore.edit { prefs -> prefs[Keys.ICON_SIZE] = option.name }
    }

    suspend fun setIconShape(option: DrawerIconShape) {
        context.vaultDataStore.edit { prefs -> prefs[Keys.ICON_SHAPE] = option.name }
    }

    suspend fun setClockStyle(option: DrawerClockStyle) {
        context.vaultDataStore.edit { prefs -> prefs[Keys.CLOCK_STYLE] = option.name }
    }

    suspend fun saveCustomTheme(name: String, state: VaultCustomizationState): CustomThemePreset? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val preset = CustomThemePreset(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            presetWallpaperId = state.presetWallpaperId,
            accentColorHex = state.accentColorHex,
            clockColorHex = state.clockColorHex,
            surfaceTintHex = state.surfaceTintHex,
            iconSizeOption = state.iconSizeOption,
            iconShapeOption = state.iconShapeOption,
            clockStyleOption = state.clockStyleOption
        )
        context.vaultDataStore.edit { prefs ->
            val current = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON]).toMutableList()
            current.add(0, preset)
            prefs[Keys.CUSTOM_THEMES_JSON] = encodeCustomThemes(current.take(12))
        }
        return preset
    }

    suspend fun applyCustomTheme(preset: CustomThemePreset) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.PRESET_WALLPAPER_ID] = preset.presetWallpaperId
            prefs[Keys.BG_MODE] = if (preset.presetWallpaperId == "amoled") {
                DrawerBackgroundMode.AMOLED.name
            } else {
                DrawerBackgroundMode.PRESET.name
            }
            prefs[Keys.ACCENT_COLOR_HEX] = preset.accentColorHex
            prefs[Keys.CLOCK_COLOR_HEX] = preset.clockColorHex
            prefs[Keys.SURFACE_TINT_HEX] = preset.surfaceTintHex
            prefs[Keys.ICON_SIZE] = preset.iconSizeOption.name
            prefs[Keys.ICON_SHAPE] = preset.iconShapeOption.name
            prefs[Keys.CLOCK_STYLE] = preset.clockStyleOption.name
        }
    }

    suspend fun deleteCustomTheme(themeId: String) {
        context.vaultDataStore.edit { prefs ->
            val updated = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON]).filterNot { it.id == themeId }
            prefs[Keys.CUSTOM_THEMES_JSON] = encodeCustomThemes(updated)
        }
    }

    private fun encodeCustomThemes(themes: List<CustomThemePreset>): String {
        val array = JSONArray()
        themes.forEach { t ->
            array.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("presetWallpaperId", t.presetWallpaperId)
                    put("accentColorHex", t.accentColorHex)
                    put("clockColorHex", t.clockColorHex)
                    put("surfaceTintHex", t.surfaceTintHex)
                    put("iconSizeOption", t.iconSizeOption.name)
                    put("iconShapeOption", t.iconShapeOption.name)
                    put("clockStyleOption", t.clockStyleOption.name)
                }
            )
        }
        return array.toString()
    }

    private fun decodeCustomThemes(raw: String?): List<CustomThemePreset> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        CustomThemePreset(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Tema"),
                            presetWallpaperId = obj.optString("presetWallpaperId", "amoled"),
                            accentColorHex = obj.optString("accentColorHex", "#38BDF8"),
                            clockColorHex = obj.optString("clockColorHex", "#F8FAFC"),
                            surfaceTintHex = obj.optString("surfaceTintHex", "#111624"),
                            iconSizeOption = runCatching {
                                DrawerIconSize.valueOf(obj.optString("iconSizeOption", "MEDIUM"))
                            }.getOrDefault(DrawerIconSize.MEDIUM),
                            iconShapeOption = runCatching {
                                DrawerIconShape.valueOf(obj.optString("iconShapeOption", "SQUIRCLE"))
                            }.getOrDefault(DrawerIconShape.SQUIRCLE),
                            clockStyleOption = runCatching {
                                DrawerClockStyle.valueOf(obj.optString("clockStyleOption", "BOLD_MONO"))
                            }.getOrDefault(DrawerClockStyle.BOLD_MONO)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
