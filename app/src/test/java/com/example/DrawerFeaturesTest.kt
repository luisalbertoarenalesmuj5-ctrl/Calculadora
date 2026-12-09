package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DrawerBackgroundMode
import com.example.data.local.DrawerClockStyle
import com.example.data.local.DrawerIconShape
import com.example.data.local.DrawerIconSize
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultDatabase
import com.example.data.local.VaultPreferencesRepository
import com.example.data.local.VaultRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DrawerFeaturesTest {

    @Test
    fun `folders and app ordering persist in Room repository`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = VaultDatabase.getInstance(context)
        val repo = VaultRepository(db.vaultAppDao(), db.vaultFolderDao())

        repo.importApp(VaultAppEntity("com.alpha.app", "Alpha", "Social"))
        repo.importApp(VaultAppEntity("com.beta.app", "Beta", "Herramientas"))
        repo.importApp(VaultAppEntity("com.gamma.app", "Gamma", "Finanzas"))

        val folder = repo.createFolder("Bancos", "#10B981")
        assertNotNull(folder)
        repo.assignAppToFolder("com.gamma.app", folder!!.id)

        // Move Gamma up before Beta
        repo.moveAppOrder("com.gamma.app", -1)
        val reordered = repo.vaultApps.first()
        val betaIdx = reordered.indexOfFirst { it.packageName == "com.beta.app" }
        val gammaIdx = reordered.indexOfFirst { it.packageName == "com.gamma.app" }
        assertTrue("Gamma should move ahead of Beta", gammaIdx in 0 until betaIdx)
        assertEquals(folder.id, reordered[gammaIdx].folderId)

        // Delete folder clears folderId without deleting apps
        repo.deleteFolder(folder.id)
        val afterDelete = repo.vaultApps.first()
        assertEquals(null, afterDelete.first { it.packageName == "com.gamma.app" }.folderId)
        assertTrue(afterDelete.any { it.packageName == "com.gamma.app" })
    }

    @Test
    fun `drawer personalization and custom themes persist via DataStore`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = VaultPreferencesRepository(context)

        prefs.selectPresetBackground("violet_aurora")
        prefs.setDrawerColors(
            accentColorHex = "#8B5CF6",
            clockColorHex = "#38BDF8",
            surfaceTintHex = "#191229"
        )
        prefs.setIconSize(DrawerIconSize.LARGE)
        prefs.setIconShape(DrawerIconShape.CIRCLE)
        prefs.setClockStyle(DrawerClockStyle.PILL_FRAME)

        val current = prefs.customizationState.first()
        assertEquals(DrawerBackgroundMode.PRESET, current.backgroundMode)
        assertEquals("violet_aurora", current.presetWallpaperId)
        assertEquals(DrawerIconSize.LARGE, current.iconSizeOption)
        assertEquals(DrawerIconShape.CIRCLE, current.iconShapeOption)
        assertEquals(DrawerClockStyle.PILL_FRAME, current.clockStyleOption)

        val savedTheme = prefs.saveCustomTheme("Neón Morado", current)
        assertNotNull(savedTheme)

        // Switch away, then re-apply saved custom theme
        prefs.selectPresetBackground("amoled")
        prefs.setIconShape(DrawerIconShape.ROUNDED_SQUARE)
        prefs.applyCustomTheme(savedTheme!!)

        val restored = prefs.customizationState.first()
        assertEquals("violet_aurora", restored.presetWallpaperId)
        assertEquals(DrawerIconShape.CIRCLE, restored.iconShapeOption)
        assertEquals(DrawerClockStyle.PILL_FRAME, restored.clockStyleOption)
        assertEquals(1, restored.savedCustomThemes.size)
    }
}
