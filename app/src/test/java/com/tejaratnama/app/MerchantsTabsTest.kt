package com.tejaratnama.app

import com.tejaratnama.app.data.service.DemoData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MerchantsTabsTest {

    private fun base(country: String, query: String): List<com.tejaratnama.app.data.model.Merchant> {
        return DemoData.merchants.filter { m ->
            (country == "all" || m.country == country) &&
                (query.isBlank() || m.name.contains(query, true) || m.goods.contains(query, true) || m.city.contains(query, true))
        }
    }

    private fun tab(base: List<com.tejaratnama.app.data.model.Merchant>, tab: Int): List<com.tejaratnama.app.data.model.Merchant> {
        return when (tab) {
            1 -> base.filter { it.role.contains("صادر") || it.role.contains("export", true) }
            2 -> base.filter { it.role.contains("وارد") || it.role.contains("import", true) }
            else -> base
        }
    }

    @Test
    fun tab0ProfilesAllCount() {
        val b = base("all", "")
        assertEquals(8, tab(b, 0).size)
    }

    @Test
    fun tab1ListingsExportersOnly() {
        val b = base("all", "")
        val t = tab(b, 1)
        assertTrue(t.isNotEmpty())
        assertTrue(t.all { it.role.contains("صادر") })
        assertEquals(5, t.size)
    }

    @Test
    fun tab2RequestsImportersOnly() {
        val b = base("all", "")
        val t = tab(b, 2)
        assertTrue(t.isNotEmpty())
        assertTrue(t.all { it.role.contains("وارد") })
        assertEquals(3, t.size)
    }

    @Test
    fun tab0CountryFilterIran() {
        val b = base("ایران", "")
        assertEquals(4, tab(b, 0).size)
        assertTrue(tab(b, 0).all { it.country == "ایران" })
    }

    @Test
    fun tab0CountryFilterTurkey() {
        val b = base("ترکیه", "")
        assertEquals(4, tab(b, 0).size)
        assertTrue(tab(b, 0).all { it.country == "ترکیه" })
    }

    @Test
    fun tab1CountryFilterTurkey() {
        val b = base("ترکیه", "")
        val t = tab(b, 1)
        assertTrue(t.isNotEmpty())
        assertTrue(t.all { it.country == "ترکیه" && it.role.contains("صادر") })
    }

    @Test
    fun tab2CountryFilterIran() {
        val b = base("ایران", "")
        val t = tab(b, 2)
        assertTrue(t.isNotEmpty())
        assertTrue(t.all { it.country == "ایران" && it.role.contains("وارد") })
    }

    @Test
    fun tab0SearchByName() {
        val b = base("all", "Mehmet")
        assertEquals(1, tab(b, 0).size)
    }

    @Test
    fun tab1SearchByName() {
        val b = base("all", "Mehmet")
        assertEquals(1, tab(b, 1).size)
    }

    @Test
    fun tab1SearchNoMatch() {
        val b = base("all", "ZZZZZ")
        assertEquals(0, tab(b, 1).size)
    }

    @Test
    fun tab2SearchByCity() {
        val b = base("all", "تهران")
        assertEquals(1, tab(b, 2).size)
    }

    @Test
    fun tab2SearchNoMatch() {
        val b = base("all", "ZZZZZ")
        assertEquals(0, tab(b, 2).size)
    }

    @Test
    fun tab1SearchAndCountryCombine() {
        val b = base("ترکیه", "قطعات")
        val t = tab(b, 1)
        assertTrue(t.isNotEmpty())
        assertTrue(t.all { it.country == "ترکیه" && it.role.contains("صادر") })
    }

    @Test
    fun tab2SearchAndCountryCombine() {
        val b = base("ایران", "ماشین")
        val t = tab(b, 2)
        assertTrue(t.isNotEmpty())
        assertTrue(t.all { it.country == "ایران" && it.role.contains("وارد") })
    }

    @Test
    fun emptyQueryReturnsAllInEachTab() {
        assertEquals(8, tab(base("all", ""), 0).size)
        assertEquals(5, tab(base("all", ""), 1).size)
        assertEquals(3, tab(base("all", ""), 2).size)
    }
}
