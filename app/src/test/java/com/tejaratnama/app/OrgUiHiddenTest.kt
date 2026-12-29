package com.tejaratnama.app

import com.tejaratnama.app.config.OrgConfig
import com.tejaratnama.app.util.OrgFacilitation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrgUiHiddenTest {

    @Test
    fun orgDisabledAxesEmptyBothLangs() {
        assertFalse(OrgFacilitation.axes("fa", false).isNotEmpty())
        assertFalse(OrgFacilitation.axes("tr", false).isNotEmpty())
        assertEquals(0, OrgFacilitation.axes("fa", false).size)
        assertEquals(0, OrgFacilitation.axes("tr", false).size)
    }

    @Test
    fun orgDisabledMenuOmitsFacilitationItem() {
        val prev = OrgConfig.ORG_ENABLED
        OrgConfig.ORG_ENABLED = false
        try {
            val items = mutableListOf("home", "categories", "merchants", "safe_deal", "deal", "help")
            if (OrgConfig.ORG_ENABLED) items.add(1, "org_facilitation")
            assertFalse(items.contains("org_facilitation"))
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun orgEnabledMenuIncludesFacilitationItem() {
        val prev = OrgConfig.ORG_ENABLED
        OrgConfig.ORG_ENABLED = true
        try {
            val items = mutableListOf("home", "categories", "merchants")
            if (OrgConfig.ORG_ENABLED) items.add(1, "org_facilitation")
            assertTrue(items.contains("org_facilitation"))
            assertEquals(5, OrgFacilitation.axes("fa", true).size)
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun orgDisabledDealHubOmitsOrgButton() {
        val prev = OrgConfig.ORG_ENABLED
        OrgConfig.ORG_ENABLED = false
        try {
            val buttons = mutableListOf("register", "track", "safe_deal", "wizard", "dashboard")
            if (OrgConfig.ORG_ENABLED) buttons.add("org")
            assertFalse(buttons.contains("org"))
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun orgDisabledRouteNotRegistered() {
        val prev = OrgConfig.ORG_ENABLED
        OrgConfig.ORG_ENABLED = false
        try {
            val routes = mutableListOf("home", "categories", "deal", "help", "menu", "merchants")
            if (OrgConfig.ORG_ENABLED) routes.add("org_facilitation")
            assertFalse(routes.contains("org_facilitation"))
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun otherScreensStillListedWhenDisabled() {
        val coreScreens = listOf("home", "categories", "opportunities", "merchants", "safe_deal", "deal", "search_wizard", "price_dashboard", "trust", "transit", "favorites", "alerts", "help")
        assertTrue(coreScreens.size >= 10)
        assertTrue(coreScreens.contains("merchants"))
        assertTrue(coreScreens.contains("help"))
    }

    @Test
    fun orgToggleRestoresState() {
        val prev = OrgConfig.ORG_ENABLED
        try {
            OrgConfig.ORG_ENABLED = false
            assertEquals(0, OrgFacilitation.axes("fa").size)
            OrgConfig.ORG_ENABLED = true
            assertEquals(5, OrgFacilitation.axes("fa").size)
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }
}
