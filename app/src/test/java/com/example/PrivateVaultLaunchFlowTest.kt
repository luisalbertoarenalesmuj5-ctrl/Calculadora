package com.example

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.device.InstalledAppsRepository
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultDatabase
import com.example.data.local.VaultPreferencesRepository
import com.example.data.local.VaultRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowPackageManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrivateVaultLaunchFlowTest {

    private lateinit var context: Context

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Before
    fun seedPinAndSecretApp() {
        runBlocking {
        context = ApplicationProvider.getApplicationContext()
        val shadowPm: ShadowPackageManager = shadowOf(context.packageManager)

        val appInfo = ApplicationInfo().apply {
            packageName = "com.demo.secret"
            name = "Mensajes Secretos"
            nonLocalizedLabel = "Mensajes Secretos"
            enabled = true
        }
        val pkgInfo = PackageInfo().apply {
            packageName = "com.demo.secret"
            versionName = "1.0"
            applicationInfo = appInfo
        }
        val actInfo = ActivityInfo().apply {
            packageName = "com.demo.secret"
            name = "com.demo.secret.MainActivity"
            applicationInfo = appInfo
            nonLocalizedLabel = "Mensajes Secretos"
            exported = true
        }
        shadowPm.installPackage(pkgInfo)
        shadowPm.addOrUpdateActivity(actInfo)
        shadowPm.addIntentFilterForActivity(
            ComponentName("com.demo.secret", "com.demo.secret.MainActivity"),
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
        )

        val db = VaultDatabase.getInstance(context)
        VaultRepository(db.vaultAppDao()).importApp(
            VaultAppEntity(
                packageName = "com.demo.secret",
                appName = "Mensajes Secretos",
                categoryLabel = "Social"
            )
        )
        VaultPreferencesRepository(context).saveNewPin("2580")
        }
    }

    @Test
    fun `repository launchApp fires startActivity intent for vaulted app`() {
        val repo = InstalledAppsRepository(context)
        val ok = repo.launchApp("com.demo.secret")
        assertTrue("launchApp should return true for installed launchable app", ok)
        val launched = shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>()).nextStartedActivity
        assertNotNull("startActivity should receive launch Intent", launched)
        assertEquals("com.demo.secret", launched?.component?.packageName ?: launched?.`package`)
    }

    @Test
    fun `wrong PIN stays in calculator, valid PIN unlocks vault, and secret app launches`() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.waitForIdle()

            // 1. Wrong PIN (9999 =) must NOT unlock Vault
            repeat(4) {
                composeRule.onNode(hasTestTag("calc_key_9")).performClick()
            }
            composeRule.onNode(hasTestTag("calc_key_equals")).performClick()
            composeRule.waitForIdle()
            composeRule.onNode(hasTestTag("calc_display_text")).assert(hasText("9999"))
            composeRule.onNode(hasTestTag("lock_vault_button")).assertDoesNotExist()

            composeRule.onNode(hasTestTag("calc_key_ac")).performClick()

            // 2. Correct PIN (2580 =) unlocks Vault
            composeRule.onNode(hasTestTag("calc_key_2")).performClick()
            composeRule.onNode(hasTestTag("calc_key_5")).performClick()
            composeRule.onNode(hasTestTag("calc_key_8")).performClick()
            composeRule.onNode(hasTestTag("calc_key_0")).performClick()
            composeRule.onNode(hasTestTag("calc_key_equals")).performClick()

            composeRule.waitUntil(timeoutMillis = 5000) {
                composeRule.onAllNodes(hasTestTag("lock_vault_button"))
                    .fetchSemanticsNodes().isNotEmpty()
            }

            // 3. Redesigned Private Space header & 3-column drawer display clock, date, home, customize, and app tile
            composeRule.onNode(hasTestTag("drawer_digital_clock")).assertExists()
            composeRule.onNode(hasTestTag("drawer_date_label")).assertExists()
            composeRule.onNode(hasTestTag("drawer_home_button"), useUnmergedTree = true).assertExists()
            composeRule.onNode(hasTestTag("drawer_customize_button")).assertExists()
            composeRule.onNode(hasTestTag("drawer_search_input")).assertExists()

            composeRule.onNode(hasTestTag("vault_apps_grid"))
                .performScrollToNode(hasText("Mensajes Secretos"))
            composeRule.waitForIdle()
            composeRule.onNode(hasText("Mensajes Secretos")).assertExists()

            // 4. Tapping the app tile directly launches the hidden app's Intent and increments launchCount
            composeRule.onNode(hasTestTag("vault_app_tile_com.demo.secret")).performClick()
            composeRule.waitUntil(timeoutMillis = 5000) {
                shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>()).peekNextStartedActivity() != null
            }
            val launched = shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>()).nextStartedActivity
            assertNotNull(launched)
            assertEquals("com.demo.secret", launched?.component?.packageName ?: launched?.`package`)

            runBlocking {
                val updated = VaultRepository(VaultDatabase.getInstance(context).vaultAppDao())
                    .vaultApps.first()
                    .firstOrNull { it.packageName == "com.demo.secret" }
                assertNotNull(updated)
                assertEquals(1, updated?.launchCount)
            }
        }
    }
}
