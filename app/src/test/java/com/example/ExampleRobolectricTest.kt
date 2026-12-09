package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
  }
}
