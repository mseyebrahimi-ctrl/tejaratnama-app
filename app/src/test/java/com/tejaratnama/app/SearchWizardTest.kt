package com.tejaratnama.app

import com.tejaratnama.app.data.model.Product
import com.tejaratnama.app.util.SearchWizard
import com.tejaratnama.app.util.SearchWizardSelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SearchWizardTest {
    @Test
    fun stepCount() {
        assertEquals(9, SearchWizard.STEP_COUNT)
    }

    @Test
    fun stepTitlesPersian() {
        val expected = arrayOf(
            "دسته‌بندی", "نوع کالا", "برند", "مشخصات/سایز",
            "بازار هدف", "نوع خرید", "مصرف نهایی", "تیراژ", "سقف بودجه"
        )
        for (i in expected.indices) {
            assertEquals(expected[i], SearchWizard.stepTitle("fa", i))
        }
    }

    @Test
    fun stepKeys() {
        val expected = arrayOf(
            "category_id", "product_type", "brand_id", "spec",
            "market", "purchase_type", "consumption", "quantity", "budget"
        )
        for (i in expected.indices) {
            assertEquals(expected[i], SearchWizard.stepKey(i))
        }
    }

    @Test
    fun validateStep0Empty() {
        val sel = SearchWizardSelection()
        assertNotNull(SearchWizard.validate(0, sel, "fa"))
        assertEquals("لطفاً یک گزینه انتخاب کنید.", SearchWizard.validate(0, sel, "fa"))
    }

    @Test
    fun validateStep0Valid() {
        val sel = SearchWizardSelection(categoryId = 1)
        assertNull(SearchWizard.validate(0, sel, "fa"))
    }

    @Test
    fun validateStep1Empty() {
        val sel = SearchWizardSelection(categoryId = 1)
        assertNotNull(SearchWizard.validate(1, sel, "fa"))
    }

    @Test
    fun validateStep1Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x")
        assertNull(SearchWizard.validate(1, sel, "fa"))
    }

    @Test
    fun validateStep2Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x")
        assertNotNull(SearchWizard.validate(2, sel, "fa"))
    }

    @Test
    fun validateStep2Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b")
        assertNull(SearchWizard.validate(2, sel, "fa"))
    }

    @Test
    fun validateStep3Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b")
        assertNotNull(SearchWizard.validate(3, sel, "fa"))
    }

    @Test
    fun validateStep3Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s")
        assertNull(SearchWizard.validate(3, sel, "fa"))
    }

    @Test
    fun validateStep4Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s")
        assertNotNull(SearchWizard.validate(4, sel, "fa"))
    }

    @Test
    fun validateStep4Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR")
        assertNull(SearchWizard.validate(4, sel, "fa"))
    }

    @Test
    fun validateStep5Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR")
        assertNotNull(SearchWizard.validate(5, sel, "fa"))
    }

    @Test
    fun validateStep5Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p")
        assertNull(SearchWizard.validate(5, sel, "fa"))
    }

    @Test
    fun validateStep6Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p")
        assertNotNull(SearchWizard.validate(6, sel, "fa"))
    }

    @Test
    fun validateStep6Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p", consumption = "c")
        assertNull(SearchWizard.validate(6, sel, "fa"))
    }

    @Test
    fun validateStep7Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p", consumption = "c")
        assertNotNull(SearchWizard.validate(7, sel, "fa"))
    }

    @Test
    fun validateStep7Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p", consumption = "c", quantity = "q")
        assertNull(SearchWizard.validate(7, sel, "fa"))
    }

    @Test
    fun validateStep8Empty() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p", consumption = "c", quantity = "q")
        assertNotNull(SearchWizard.validate(8, sel, "fa"))
    }

    @Test
    fun validateStep8Valid() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p", consumption = "c", quantity = "q", budget = "bk")
        assertNull(SearchWizard.validate(8, sel, "fa"))
        assertNull(SearchWizard.validate(0, sel, "fa"))
    }

    @Test
    fun canAdvance() {
        val sel = SearchWizardSelection(categoryId = 1, productType = "x", brand = "b", spec = "s", market = "IR", purchaseType = "p", consumption = "c", quantity = "q", budget = "bk")
        assertEquals(true, SearchWizard.canAdvance(0, sel))
        val empty = SearchWizardSelection()
        assertEquals(false, SearchWizard.canAdvance(0, empty))
    }

    @Test
    fun filterByCategory() {
        val products = listOf(
            Product(1, "a", "a", "b", 1, null, 10.0, 20.0),
            Product(2, "c", "c", "d", 2, null, 30.0, 40.0)
        )
        val sel = SearchWizardSelection(categoryId = 1)
        val res = SearchWizard.filterProducts(products, sel)
        assertEquals(1, res.size)
        assertEquals(1, res.first().id)
    }

    @Test
    fun filterByProductType() {
        val products = listOf(
            Product(1, "apple", "elma", "b", 1, null, 10.0, 20.0),
            Product(2, "banana", "muz", "d", 2, null, 30.0, 40.0)
        )
        val sel = SearchWizardSelection(productType = "apple")
        val res = SearchWizard.filterProducts(products, sel)
        assertEquals(1, res.size)
        assertEquals(1, res.first().id)
    }

    @Test
    fun turkishValidationMessage() {
        val sel = SearchWizardSelection()
        assertEquals("Lütfen bir seçenek seçin.", SearchWizard.validate(0, sel, "tr"))
    }
}
