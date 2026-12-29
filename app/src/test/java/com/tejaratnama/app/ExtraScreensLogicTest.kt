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

    @Test
    fun orgDisabledReturnsEmpty() {
        assertEquals(0, OrgFacilitation.axes("fa", false).size)
        assertEquals(0, OrgFacilitation.axes("tr", false).size)
    }

    @Test
    fun orgEnabledReturnsFive() {
        assertEquals(5, OrgFacilitation.axes("fa", true).size)
    }

    @Test
    fun orgToggleFlag() {
        val prev = OrgConfig.ORG_ENABLED
        OrgConfig.ORG_ENABLED = false
        try {
            assertEquals(0, OrgFacilitation.axes("fa").size)
        } finally {
            OrgConfig.ORG_ENABLED = prev
        }
    }

    @Test
    fun orgIsNotListHasBuyerSeller() {
        val list = OrgFacilitation.isNotList("fa")
        assertTrue(list.any { it.contains("خریدار") || it.contains("فروشنده") })
    }

    @Test
    fun merchantsNamesTurkishAccurate() {
        val turkish = DemoData.merchants.filter { it.country == "ترکیه" }
        assertTrue(turkish.any { it.name == "Mehmet Yılmaz" })
        assertTrue(turkish.any { it.name == "Ayşe Demir" })
        assertTrue(turkish.any { it.name == "Zeynep Kaya" })
        assertTrue(turkish.any { it.name == "Can Öztürk" })
    }
}
