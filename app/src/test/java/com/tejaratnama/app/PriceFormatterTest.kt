package com.tejaratnama.app

import com.tejaratnama.app.util.PriceFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceFormatterTest {
    @Test
    fun percentUsesDotInPersian() {
        assertEquals("40.000%", PriceFormatter.formatPercent(40.0, "fa"))
    }

    @Test
    fun percentUsesCommaInTurkish() {
        assertEquals("40,000%", PriceFormatter.formatPercent(40.0, "tr"))
    }

    @Test
    fun priceDifference() {
        assertEquals(40.0, PriceFormatter.priceDifferencePercent(16800000.0, 1000.0, 12000.0), 0.001)
    }
}
