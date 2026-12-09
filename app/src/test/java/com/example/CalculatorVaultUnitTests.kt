package com.example

import com.example.data.device.OemCompatibilityAnalyzer
import com.example.domain.CalculatorEngine
import com.example.domain.PinSecurityHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorVaultUnitTests {

    @Test
    fun calculatorEvaluatesOrderOfOperationsAndDecimals() {
        assertEquals("14", CalculatorEngine.evaluate("2+3×4").getOrNull())
        assertEquals("20", CalculatorEngine.evaluate("(2+3)×4").getOrNull())
        assertEquals("0.3", CalculatorEngine.evaluate("0.1+0.2").getOrNull())
        assertEquals("50", CalculatorEngine.evaluate("200×25%").getOrNull())
        assertTrue(CalculatorEngine.evaluate("10÷0").isFailure)
    }

    @Test
    fun pinSecurityHelperHashesAndVerifiesWithSalt() {
        assertTrue(PinSecurityHelper.isValidPinFormat("2580"))
        assertFalse(PinSecurityHelper.isValidPinFormat("123"))
        assertFalse(PinSecurityHelper.isValidPinFormat("12ab"))

        val hash1 = PinSecurityHelper.hashSecret("2580")
        val hash2 = PinSecurityHelper.hashSecret("2580")
        assertTrue(hash1.hashBase64 != hash2.hashBase64)
        assertTrue(PinSecurityHelper.verifySecret("2580", hash1.hashBase64, hash1.saltBase64))
        assertFalse(PinSecurityHelper.verifySecret("0000", hash1.hashBase64, hash1.saltBase64))
    }

    @Test
    fun oemCatalogIncludesRequiredBrandsAndExcludesSamsung() {
        val names = OemCompatibilityAnalyzer.supportedOemCatalog.map { it.manufacturerName }
        val expected = listOf(
            "Xiaomi", "Redmi", "Motorola", "Huawei", "Honor",
            "OPPO", "Realme", "Vivo", "Tecno", "Infinix", "Otros Android compatibles"
        )
        expected.forEach { brand ->
            assertTrue("Missing $brand", names.contains(brand))
        }
        assertFalse(
            "Samsung must NOT be included as a target manufacturer",
            names.any { it.contains("samsung", ignoreCase = true) }
        )
    }
}
