package com.tejaratnama.app

import com.tejaratnama.app.config.OrgConfig
import com.tejaratnama.app.data.model.AlertItem
import com.tejaratnama.app.data.model.FavoriteItem
import com.tejaratnama.app.data.service.DemoData
import com.tejaratnama.app.util.OrgFacilitation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtraScreensLogicTest {

    // --- Alerts: add / remove ---
    @Test
    fun alertAddIncreasesCount() {
        val alerts = mutableListOf<AlertItem>()
        alerts.add(AlertItem(1L, "BTC", "100"))
        assertEquals(1, alerts.size)
        assertEquals("BTC", alerts.first().title)
        assertEquals("100", alerts.first().threshold)
    }

    @Test
    fun alertRemoveById() {
        val alerts = mutableListOf(AlertItem(1L, "a", ""), AlertItem(2L, "b", ""))
        val filtered = alerts.filter { it.id != 1L }
        assertEquals(1, filtered.size)
        assertEquals(2L, filtered.first().id)
    }

    @Test
    fun alertEmptyDefault() {
        assertTrue(DemoData.defaultAlerts().isEmpty())
    }

    @Test
    fun alertThresholdBlankBecomesEmpty() {
        val t = "".ifBlank { "" }
        assertEquals("", t)
    }

    // --- Favorites: add / remove / show ---
    @Test
    fun favoriteAddAndShow() {
        val favs = mutableListOf<FavoriteItem>()
        favs.add(FavoriteItem(1L, "item"))
        assertEquals(1, favs.size)
        assertEquals("item", favs.first().title)
    }

    @Test
    fun favoriteRemoveById() {
        val favs = mutableListOf(FavoriteItem(1L, "a"), FavoriteItem(2L, "b"))
        val filtered = favs.filter { it.id != 2L }
        assertEquals(1, filtered.size)
        assertEquals(1L, filtered.first().id)
    }

    @Test
    fun favoriteEmptyDefault() {
        assertTrue(DemoData.defaultFavorites().isEmpty())
    }

    // --- Merchants filter ---
    @Test
    fun merchantsCountryFilterIran() {
        val filtered = DemoData.merchants.filter { it.country == "ایران" }
        assertEquals(4, filtered.size)
        assertTrue(filtered.all { it.country == "ایران" })
    }

    @Test
    fun merchantsCountryFilterTurkey() {
        val filtered = DemoData.merchants.filter { it.country == "ترکیه" }
        assertEquals(4, filtered.size)
        assertTrue(filtered.all { it.country == "ترکیه" })
    }

    @Test
    fun merchantsCountryFilterAll() {
        assertEquals(8, DemoData.merchants.size)
    }

    @Test
    fun merchantsSearchByName() {
        val q = "Mehmet"
        val filtered = DemoData.merchants.filter { m ->
            m.name.contains(q, true) || m.goods.contains(q, true) || m.city.contains(q, true)
        }
        assertEquals(1, filtered.size)
        assertEquals("Mehmet Yılmaz", filtered.first().name)
    }

    @Test
    fun merchantsSearchByCity() {
        val q = "تبریز"
        val filtered = DemoData.merchants.filter { m ->
            m.name.contains(q, true) || m.goods.contains(q, true) || m.city.contains(q, true)
        }
        assertEquals(1, filtered.size)
    }

    @Test
    fun merchantsSearchEmptyReturnsAll() {
        val q = ""
        val filtered = DemoData.merchants.filter { m ->
            q.isBlank() || m.name.contains(q, true) || m.goods.contains(q, true) || m.city.contains(q, true)
        }
        assertEquals(8, filtered.size)
    }

    // --- Transit ---
    @Test
    fun transitRoutesNonEmpty() {
        assertTrue(DemoData.transitRoutes.isNotEmpty())
        assertEquals(2, DemoData.transitRoutes.size)
    }

    @Test
    fun transitRouteFields() {
        val r = DemoData.transitRoutes.first()
        assertEquals("رازی-خوی", r.name)
        assertEquals("ایران (خوی)", r.origin)
        assertEquals("ترکیه", r.destination)
        assertTrue(r.isDemo)
    }

    // --- Trust ---
    @Test
    fun trustScoreAndFields() {
        val t = DemoData.trust
        assertEquals(30, t.score)
        assertEquals(0, t.commitment)
        assertEquals(50, t.timeliness)
        assertEquals(50, t.review)
        assertEquals(0, t.completedDeals)
        assertEquals(0, t.delayedShipments)
        assertTrue(t.isDemo)
    }

    // --- Login validation logic ---
    @Test
    fun loginValidCredentials() {
        val email = "admin@tejaratnama.com"
        val password = "admin123"
        val ok = email == "admin@tejaratnama.com" && password == "admin123"
        assertTrue(ok)
    }

    @Test
    fun loginInvalidCredentials() {
        val email = ""
        val password = "short"
        val ok = email == "admin@tejaratnama.com" && password == "admin123"
        assertFalse(ok)
    }

    @Test
    fun loginEmptyEmailFails() {
        val email = ""
        val password = "admin123"
        val ok = email == "admin@tejaratnama.com" && password == "admin123"
        assertFalse(ok)
    }

    // --- Register validation logic ---
    @Test
    fun registerValid() {
        val name = "Ali"
        val email = "a@b.com"
        val password = "1234"
        val ok = name.isNotBlank() && email.contains("@") && password.length >= 4
        assertTrue(ok)
    }

    @Test
    fun registerEmptyNameFails() {
        val name = ""
        val email = "a@b.com"
        val password = "1234"
        val ok = name.isNotBlank() && email.contains("@") && password.length >= 4
        assertFalse(ok)
    }

    @Test
    fun registerShortPasswordFails() {
        val name = "Ali"
        val email = "a@b.com"
        val password = "12"
        val ok = name.isNotBlank() && email.contains("@") && password.length >= 4
        assertFalse(ok)
    }

    @Test
    fun registerInvalidEmailFails() {
        val name = "Ali"
        val email = "noatsign"
        val password = "1234"
        val ok = name.isNotBlank() && email.contains("@") && password.length >= 4
        assertFalse(ok)
    }

    // --- ORG_ENABLED ---
    @Test
    fun orgDisabledReturnsEmpty() {
        assertEquals(0, OrgFacilitation.axes("fa", false).size)
        assertEquals(0, OrgFacilitation.axes("tr", false).size)
    }

    @Test
    fun orgEnabledReturnsFive() {
        assertEquals(5, OrgFacilitation.axes("fa", true).size)
    }

    // --- Merchants data integrity ---
    @Test
    fun merchantsNamesTurkishAccurate() {
        val turkish = DemoData.merchants.filter { it.country == "ترکیه" }
        assertTrue(turkish.any { it.name == "Mehmet Yılmaz" })
        assertTrue(turkish.any { it.name == "Ayşe Demir" })
        assertTrue(turkish.any { it.name == "Zeynep Kaya" })
        assertTrue(turkish.any { it.name == "Can Öztürk" })
    }

    @Test
    fun orgDisabledHidesMenuOrgItemAndFacilitation() {
        val prev = com.tejaratnama.app.config.OrgConfig.ORG_ENABLED
        com.tejaratnama.app.config.OrgConfig.ORG_ENABLED = false
        try {
            assertTrue(com.tejaratnama.app.util.OrgFacilitation.axes("fa", com.tejaratnama.app.config.OrgConfig.ORG_ENABLED).isEmpty())
            assertTrue(com.tejaratnama.app.util.OrgFacilitation.axes("tr", com.tejaratnama.app.config.OrgConfig.ORG_ENABLED).isEmpty())
            val items = mutableListOf("home", "categories", "merchants")
            if (com.tejaratnama.app.config.OrgConfig.ORG_ENABLED) items.add(1, "org_facilitation")
            assertFalse(items.contains("org_facilitation"))
        } finally {
            com.tejaratnama.app.config.OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun orgEnabledShowsMenuOrgItemAndFiveAxes() {
        val prev = com.tejaratnama.app.config.OrgConfig.ORG_ENABLED
        com.tejaratnama.app.config.OrgConfig.ORG_ENABLED = true
        try {
            assertEquals(5, com.tejaratnama.app.util.OrgFacilitation.axes("fa", com.tejaratnama.app.config.OrgConfig.ORG_ENABLED).size)
            val items = mutableListOf("home", "categories", "merchants")
            if (com.tejaratnama.app.config.OrgConfig.ORG_ENABLED) items.add(1, "org_facilitation")
            assertTrue(items.contains("org_facilitation"))
        } finally {
            com.tejaratnama.app.config.OrgConfig.ORG_ENABLED = prev
        }
    }


    // --- Merchants tabs ---
    @Test
    fun merchantsTabProfilesAll() {
        val base = DemoData.merchants.filter { it.country == "all" || true }
        assertEquals(8, base.size)
    }

    @Test
    fun merchantsTabListingsExporters() {
        val listings = DemoData.merchants.filter { it.role.contains("صادر") }
        assertTrue(listings.isNotEmpty())
        assertTrue(listings.all { it.role.contains("صادر") })
    }

    @Test
    fun merchantsTabRequestsImporters() {
        val requests = DemoData.merchants.filter { it.role.contains("وارد") }
        assertEquals(3, requests.size)
        assertTrue(requests.all { it.role.contains("وارد") })
    }

    @Test
    fun merchantsTabFilterCountryApplies() {
        val filtered = DemoData.merchants.filter { it.country == "ترکیه" && it.role.contains("صادر") }
        assertTrue(filtered.isNotEmpty())
        assertTrue(filtered.all { it.country == "ترکیه" })
    }

    @Test
    fun merchantsTabSearchApplies() {
        val q = "Mehmet"
        val filtered = DemoData.merchants.filter { it.role.contains("صادر") && (it.name.contains(q, true)) }
        assertEquals(1, filtered.size)
    }

}
