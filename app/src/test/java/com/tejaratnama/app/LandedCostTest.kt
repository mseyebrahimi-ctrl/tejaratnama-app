package com.tejaratnama.app

import com.tejaratnama.app.util.LandedCost
import com.tejaratnama.app.util.PriceAlertValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LandedCostTest {

    @Test
    fun basicCalculation() {
        val r = LandedCost.calculate(LandedCost.Inputs(100.0, 10.0, 5.0, 2.0, 1.0))
        assertEquals(1000.0, r.turkeyInToman, 0.001)
        assertEquals(50.0, r.shippingInToman, 0.001)
        assertEquals(20.0, r.customsInToman, 0.001)
        assertEquals(10.0, r.otherInToman, 0.001)
        assertEquals(1080.0, r.totalInToman, 0.001)
    }

    @Test
    fun zeroExtras() {
        val r = LandedCost.calculate(LandedCost.Inputs(50.0, 12.0))
        assertEquals(600.0, r.totalInToman, 0.001)
        assertEquals(0.0, r.shippingInToman, 0.001)
    }

    @Test
    fun invalidRate() {
        assertFalse(LandedCost.isValidRate(0.0))
        assertFalse(LandedCost.isValidRate(-5.0))
        assertTrue(LandedCost.isValidRate(12000.0))
    }

    @Test
    fun formatUnknown() {
        assertEquals("محاسبه‌نشده", LandedCost.formatUnknown(null))
        assertEquals("محاسبه‌نشده", LandedCost.formatUnknown(0.0))
        assertTrue(LandedCost.formatUnknown(1000.0).contains("1"))
    }
}

class PriceAlertValidatorTest {
    @Test
    fun validFloorOnly() {
        assertTrue(PriceAlertValidator.isValid("100", ""))
    }

    @Test
    fun validCeilingOnly() {
        assertTrue(PriceAlertValidator.isValid("", "200"))
    }

    @Test
    fun validBoth() {
        assertTrue(PriceAlertValidator.isValid("100", "200"))
    }

    @Test
    fun invalidFloorGreaterThanCeiling() {
        assertFalse(PriceAlertValidator.isValid("200", "100"))
    }

    @Test
    fun invalidNegative() {
        assertFalse(PriceAlertValidator.isValid("-1", "10"))
        assertFalse(PriceAlertValidator.isValid("1", "-2"))
    }

    @Test
    fun invalidBothEmpty() {
        assertFalse(PriceAlertValidator.isValid("", ""))
    }

    @Test
    fun invalidNonNumeric() {
        assertFalse(PriceAlertValidator.isValid("abc", "10"))
    }
}
