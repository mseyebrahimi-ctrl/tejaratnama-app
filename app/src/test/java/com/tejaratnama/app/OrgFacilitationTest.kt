package com.tejaratnama.app

import com.tejaratnama.app.config.OrgConfig
import com.tejaratnama.app.util.OrgFacilitation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrgFacilitationTest {
    @Test
    fun disabledReturnsEmpty() {
        assertEquals(0, OrgFacilitation.axes("fa", false).size)
        assertEquals(0, OrgFacilitation.axes("tr", false).size)
    }

    @Test
    fun enabledReturnsFiveAxes() {
        assertEquals(5, OrgFacilitation.axes("fa", true).size)
        assertEquals(5, OrgFacilitation.axes("tr", true).size)
    }

    @Test
    fun toggleFlagControlsDefault() {
        val prev = OrgConfig.ORG_ENABLED
        OrgConfig.ORG_ENABLED = false
        try {
            assertEquals(0, OrgFacilitation.axes("fa").size)
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun isNotListContainsNotBuyerSeller() {
        val list = OrgFacilitation.isNotList("fa")
        assertTrue(list.any { it.contains("خریدار") || it.contains("فروشنده") })
    }
}
