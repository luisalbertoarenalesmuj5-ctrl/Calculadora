package com.example

import android.content.Context
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Calculator Vault Pro", appName)
  }

  @Test
  fun `detects target OEM and excludes Samsung`() {
    val shadowBuildXiaomi = org.robolectric.shadows.ShadowBuild::class.java
    org.robolectric.shadows.ShadowBuild.setManufacturer("Xiaomi")
    org.robolectric.shadows.ShadowBuild.setBrand("Redmi")
    org.robolectric.shadows.ShadowBuild.setModel("Redmi Note 13")
    val xiaomiProfile = com.example.data.device.OemCompatibilityAnalyzer.analyzeCurrentDevice()
    assertEquals(
      com.example.data.device.DeviceCompatibilityStatus.SUPPORTED_TARGET_OEM,
      xiaomiProfile.status
    )

    org.robolectric.shadows.ShadowBuild.setManufacturer("samsung")
    org.robolectric.shadows.ShadowBuild.setBrand("samsung")
    org.robolectric.shadows.ShadowBuild.setModel("SM-S928B")
    val samsungProfile = com.example.data.device.OemCompatibilityAnalyzer.analyzeCurrentDevice()
    assertEquals(
      com.example.data.device.DeviceCompatibilityStatus.EXCLUDED_SAMSUNG,
      samsungProfile.status
    )

    val xiaomiGuide = com.example.data.device.OemCompatibilityAnalyzer.getCurrentOemGuide(xiaomiProfile)
    assertEquals("redmi", xiaomiGuide.id)
  }

  @Test
  fun `launcher visibility detects installed vs missing packages and toggles private launcher`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.device.InstalledAppsRepository(context)
    val missingStatus = repo.checkLauncherVisibility("com.nonexistent.fake.app.pkg")
    assertEquals(
      com.example.data.device.InstalledAppsRepository.AppVisibilityStatus.NOT_INSTALLED,
      missingStatus
    )

    assertEquals(true, repo.setPrivateLauncherComponentEnabled(true))
    assertEquals(true, repo.isPrivateLauncherComponentEnabled())
    assertEquals(true, repo.setPrivateLauncherComponentEnabled(false))
    assertEquals(false, repo.isPrivateLauncherComponentEnabled())
  }

  @get:org.junit.Rule
  val composeTestRule = androidx.compose.ui.test.junit4.createAndroidComposeRule<MainActivity>()

  @Test
  fun `calculator math and inline PIN setup unlock vault`() {
    // 1. Standard calculation: 9 * 9 = 81
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_9")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_mul")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_9")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_equals")).performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_display_text"))
      .assert(androidx.compose.ui.test.hasText("81"))

    // Clear
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_ac")).performClick()

    // 2. First-time inline PIN setup directly in calculator: 2580 = -> confirm 2580 =
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_2")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_5")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_8")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_0")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_equals")).performClick()
    composeTestRule.waitForIdle()

    // Should prompt inline confirmation
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_inline_notice")).assertExists()

    // Confirm 2580 =
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_2")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_5")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_8")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_0")).performClick()
    composeTestRule.onNode(androidx.compose.ui.test.hasTestTag("calc_key_equals")).performClick()

    composeTestRule.waitUntil(timeoutMillis = 5000) {
      composeTestRule.onAllNodes(androidx.compose.ui.test.hasTestTag("lock_vault_button"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNode(hasTestTag("lock_vault_button")).assertExists()
    composeTestRule.onNode(hasTestTag("private_hiding_mode_card")).assertExists()

    // 3. Switch to Base Segura, Compatibility & Security tabs inside Vault
    composeTestRule.onNode(hasTestTag("tab_cloud_base")).performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNode(hasTestTag("cloud_vault_auth_list"))
      .performScrollToNode(hasTestTag("cloud_google_signin_button"))
    composeTestRule.onNode(hasTestTag("cloud_google_signin_button")).assertExists()

    composeTestRule.onNode(hasTestTag("tab_compatibility")).performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNode(hasTestTag("device_compatibility_card")).assertExists()

    composeTestRule.onNode(hasTestTag("tab_security")).performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNode(hasTestTag("private_launcher_switch")).assertExists()
    composeTestRule.onNode(hasText("Ocultar de apps recientes")).assertExists()
    composeTestRule.onNode(hasText("Bloquear capturas en Espacio Privado")).assertExists()
    composeTestRule.onNode(hasTestTag("security_list"))
      .performScrollToNode(hasTestTag("save_changed_pin_button"))
    composeTestRule.onNode(hasTestTag("save_changed_pin_button")).assertExists()

    composeTestRule.onNode(hasTestTag("tab_vault_space")).performClick()
    composeTestRule.waitForIdle()

    // 4. Lock back to calculator and re-unlock with single PIN entry 2580 =
    composeTestRule.onNode(hasTestTag("lock_vault_button")).performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      composeTestRule.onAllNodes(hasTestTag("calc_key_2"))
        .fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNode(hasTestTag("calc_key_2")).performClick()
    composeTestRule.onNode(hasTestTag("calc_key_5")).performClick()
    composeTestRule.onNode(hasTestTag("calc_key_8")).performClick()
    composeTestRule.onNode(hasTestTag("calc_key_0")).performClick()
    composeTestRule.onNode(hasTestTag("calc_key_equals")).performClick()

    composeTestRule.waitUntil(timeoutMillis = 5000) {
      composeTestRule.onAllNodes(hasTestTag("lock_vault_button"))
        .fetchSemanticsNodes().isNotEmpty()
    }
  }
}
