package com.example

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.device.DeviceCompatibilityStatus
import com.example.data.device.InstalledAppsRepository
import com.example.data.device.OemCompatibilityAnalyzer
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultDatabase
import com.example.data.local.VaultRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowBuild
import org.robolectric.shadows.ShadowPackageManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrivateVaultVerificationTest {

    private lateinit var context: Context
    private lateinit var appsRepo: InstalledAppsRepository

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Before
    fun setupShadowAppsAndVault() {
        runBlocking {
            context = ApplicationProvider.getApplicationContext()
            appsRepo = InstalledAppsRepository(context)
            val shadowPm: ShadowPackageManager = shadowOf(context.packageManager)

            registerShadowLauncherApp(
                shadowPm = shadowPm,
                packageName = "com.demo.visible",
                activityName = "com.demo.visible.MainActivity",
                label = "Notas Públicas"
            )
            registerShadowLauncherApp(
                shadowPm = shadowPm,
                packageName = "com.demo.secret",
                activityName = "com.demo.secret.MainActivity",
                label = "Mensajes Secretos"
            )

            val db = VaultDatabase.getInstance(context)
            VaultRepository(db.vaultAppDao()).importApp(
                VaultAppEntity(
                    packageName = "com.demo.secret",
                    appName = "Mensajes Secretos",
                    categoryLabel = "Social"
                )
            )

            // Enable optional PrivateLauncherActivity before launching it
            appsRepo.setPrivateLauncherComponentEnabled(true)
        }
    }

    @Test
    fun `private launcher repository lists installed apps and vault stores secret app`() = runBlocking {
        val installed = appsRepo.loadCompatibleInstalledApps()
        val vaulted = VaultRepository(VaultDatabase.getInstance(context).vaultAppDao()).vaultApps.first()

        assertEquals(true, installed.any { it.packageName == "com.demo.visible" })
        assertEquals(true, installed.any { it.packageName == "com.demo.secret" })
        assertEquals(true, vaulted.any { it.packageName == "com.demo.secret" })
    }

    @Test
    fun `private launcher UI hides secret app from drawer and launches calculator`() {
        ActivityScenario.launch(PrivateLauncherActivity::class.java).use { scenario ->
            composeRule.waitUntil(timeoutMillis = 5000) {
                composeRule.onAllNodes(hasText("Notas Públicas"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            // 1. Non-imported app IS visible in Private Launcher drawer
            composeRule.onNode(hasText("Notas Públicas")).assertExists()

            // 2. Imported secret app IS HIDDEN from Private Launcher drawer
            composeRule.onNode(hasText("Mensajes Secretos")).assertDoesNotExist()

            // 3. Disguised Calculator tile IS present and clicking it opens MainActivity
            composeRule.onNode(hasTestTag("private_launcher_calc_tile")).assertExists().performClick()

            scenario.onActivity { activity ->
                val startedIntent = shadowOf(activity).nextStartedActivity
                assertNotNull(startedIntent)
                assertEquals(MainActivity::class.java.name, startedIntent?.component?.className)
            }
        }
    }

    @Test
    fun `oem compatibility matrix verifies all 10 supported brands, generic android, and excludes samsung`() {
        val targetBrands = listOf(
            Triple("Xiaomi", "Xiaomi", "23127PN0CG") to "xiaomi",
            Triple("Xiaomi", "Redmi", "23090RA98G") to "redmi",
            Triple("motorola", "motorola", "moto g84 5G") to "motorola",
            Triple("HUAWEI", "HUAWEI", "ELS-NX9") to "huawei",
            Triple("HONOR", "HONOR", "BVL-AN16") to "honor",
            Triple("OPPO", "OPPO", "CPH2581") to "oppo",
            Triple("realme", "realme", "RMX3840") to "realme",
            Triple("vivo", "vivo", "V2307") to "vivo",
            Triple("TECNO", "TECNO", "TECNO KL7") to "tecno",
            Triple("INFINIX", "Infinix", "Infinix X6833B") to "infinix"
        )

        targetBrands.forEach { (triple, expectedId) ->
            ShadowBuild.setManufacturer(triple.first)
            ShadowBuild.setBrand(triple.second)
            ShadowBuild.setModel(triple.third)
            val profile = OemCompatibilityAnalyzer.analyzeCurrentDevice()
            assertEquals("Expected SUPPORTED_TARGET_OEM for $triple", DeviceCompatibilityStatus.SUPPORTED_TARGET_OEM, profile.status)
            assertEquals(expectedId, OemCompatibilityAnalyzer.getCurrentOemGuide(profile).id)
        }

        // Generic compatible Android
        ShadowBuild.setManufacturer("Google")
        ShadowBuild.setBrand("google")
        ShadowBuild.setModel("Pixel 8")
        assertEquals(
            DeviceCompatibilityStatus.SUPPORTED_GENERIC_ANDROID,
            OemCompatibilityAnalyzer.analyzeCurrentDevice().status
        )

        // Samsung explicitly excluded
        ShadowBuild.setManufacturer("samsung")
        ShadowBuild.setBrand("samsung")
        ShadowBuild.setModel("SM-S928B")
        assertEquals(
            DeviceCompatibilityStatus.EXCLUDED_SAMSUNG,
            OemCompatibilityAnalyzer.analyzeCurrentDevice().status
        )
    }

    @Test
    @Config(sdk = [25])
    fun `detects Android older than 8_0 as unsupported old version`() {
        ShadowBuild.setManufacturer("Xiaomi")
        ShadowBuild.setBrand("Redmi")
        ShadowBuild.setModel("Redmi 5")
        val profile = OemCompatibilityAnalyzer.analyzeCurrentDevice()
        assertEquals(false, profile.isAndroid8OrNewer)
        assertEquals(DeviceCompatibilityStatus.UNSUPPORTED_OLD_ANDROID, profile.status)
    }

    @Test
    fun `private launcher component toggle updates launcher status cleanly`() {
        assertEquals(true, appsRepo.isPrivateLauncherComponentEnabled())
        assertEquals(true, appsRepo.setPrivateLauncherComponentEnabled(false))
        assertEquals(false, appsRepo.getPrivateLauncherStatus().isComponentEnabled)
        assertEquals(true, appsRepo.setPrivateLauncherComponentEnabled(true))
        assertEquals(true, appsRepo.getPrivateLauncherStatus().isComponentEnabled)
    }

    private fun registerShadowLauncherApp(
        shadowPm: ShadowPackageManager,
        packageName: String,
        activityName: String,
        label: String
    ) {
        val appInfo = ApplicationInfo().apply {
            this.packageName = packageName
            this.name = label
            this.nonLocalizedLabel = label
            this.enabled = true
        }
        val pkgInfo = PackageInfo().apply {
            this.packageName = packageName
            this.versionName = "1.0"
            this.applicationInfo = appInfo
        }
        val actInfo = ActivityInfo().apply {
            this.packageName = packageName
            this.name = activityName
            this.applicationInfo = appInfo
            this.nonLocalizedLabel = label
            this.exported = true
        }
        shadowPm.installPackage(pkgInfo)
        shadowPm.addOrUpdateActivity(actInfo)
        val component = ComponentName(packageName, activityName)
        shadowPm.addIntentFilterForActivity(
            component,
            IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
        )
    }
}
