package com.tejaratnama.app

import com.tejaratnama.app.util.SearchWizard
import com.tejaratnama.app.util.SearchWizardSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class SearchWizardTest {

    @Test
    fun stepCount() {
        assertEquals(9, SearchWizard.STEP_COUNT)
    }

    @Test
    fun stepKeysMatchSite() {
        val expected = arrayOf(
            "category_id", "product_type", "brand_id", "spec",
            "market", "purchase_type", "consumption", "quantity", "budget"
        )
        for (i in expected.indices) {
            assertEquals(expected[i], SearchWizard.stepKey(i))
        }
    }

    @Test
    fun stepTitlesFa() {
        val expected = arrayOf(
            "دسته‌بندی", "نوع کالا", "برند", "مشخصات/سایز",
            "بازار هدف", "نوع خرید", "مصرف نهایی", "تیراژ", "سقف بودجه"
        )
        for (i in expected.indices) {
            assertEquals(expected[i], SearchWizard.stepTitle("fa", i))
        }
    }

    @Test
    fun stepTitlesTr() {
        val expected = arrayOf(
            "Kategori", "Ürün türü", "Marka", "Özellik/Boyut",
            "Hedef pazar", "Alım türü", "Son kullanım", "Adet/Miktar", "Bütçe üst sınırı"
        )
        for (i in expected.indices) {
            assertEquals(expected[i], SearchWizard.stepTitle("tr", i))
        }
    }

    private val msgFa = "لطفاً یک گزینه انتخاب کنید."
    private val msgTr = "Lütfen bir seçenek seçin."

    @Test
    fun step0EmptyInvalid() {
        val sel = SearchWizardSelection()
        assertEquals(msgFa, SearchWizard.validate(0, sel, "fa"))
        assertEquals(msgTr, SearchWizard.validate(0, sel, "tr"))
    }

    @Test
    fun step0Valid() {
        val sel = SearchWizardSelection(categoryId = 1)
        assertNull(SearchWizard.validate(0, sel, "fa"))
        assertTrue(SearchWizard.canAdvance(0, sel))
    }

    @Test
    fun step1EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1)
        assertEquals(msgFa, SearchWizard.validate(1, sel, "fa"))
    }

    @Test
    fun step1Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x")
        assertNull(SearchWizard.validate(1, sel, "fa"))
    }

    @Test
    fun step2EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x")
        assertEquals(msgFa, SearchWizard.validate(2, sel, "fa"))
    }

    @Test
    fun step2Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b")
        assertNull(SearchWizard.validate(2, sel, "fa"))
    }

    @Test
    fun step3EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b")
        assertEquals(msgFa, SearchWizard.validate(3, sel, "fa"))
    }

    @Test
    fun step3Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s")
        assertNull(SearchWizard.validate(3, sel, "fa"))
    }

    @Test
    fun step4EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s")
        assertEquals(msgFa, SearchWizard.validate(4, sel, "fa"))
    }

    @Test
    fun step4Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m")
        assertNull(SearchWizard.validate(4, sel, "fa"))
    }

    @Test
    fun step5EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m")
        assertEquals(msgFa, SearchWizard.validate(5, sel, "fa"))
    }

    @Test
    fun step5Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p")
        assertNull(SearchWizard.validate(5, sel, "fa"))
    }

    @Test
    fun step6EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p")
        assertEquals(msgFa, SearchWizard.validate(6, sel, "fa"))
    }

    @Test
    fun step6Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p", consumption = "c")
        assertNull(SearchWizard.validate(6, sel, "fa"))
    }

    @Test
    fun step7EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p", consumption = "c")
        assertEquals(msgFa, SearchWizard.validate(7, sel, "fa"))
    }

    @Test
    fun step7Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p", consumption = "c", quantity = "q")
        assertNull(SearchWizard.validate(7, sel, "fa"))
    }

    @Test
    fun step8EmptyInvalid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p", consumption = "c", quantity = "q")
        assertEquals(msgFa, SearchWizard.validate(8, sel, "fa"))
    }

    @Test
    fun step8Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "m", purchaseType = "p", consumption = "c", quantity = "q", budget = "bd")
        assertNull(SearchWizard.validate(8, sel, "fa"))
    }

    @Test
    fun outOfRangeStepReturnsNull() {
        val sel = SearchWizardSelection()
        assertNull(SearchWizard.validate(9, sel, "fa"))
        assertNull(SearchWizard.validate(-1, sel, "fa"))
    }

    @Test
    fun canAdvanceFalseWhenEmpty() {
        val sel = SearchWizardSelection()
        assertFalse(SearchWizard.canAdvance(0, sel))
    }

    @Test
    fun stepTitleFaHelper() {
        assertEquals("دسته‌بندی", SearchWizard.stepTitleFa(0))
        assertEquals("سقف بودجه", SearchWizard.stepTitleFa(8))
    }
}
