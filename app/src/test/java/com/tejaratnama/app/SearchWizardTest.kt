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
    fun validateOriginEmpty() {
        val sel = SearchWizardSelection()
        assertNotNull(SearchWizard.validate(0, sel, "fa"))
    }

    @Test
    fun validateDestinationSameAsOrigin() {
        val sel = SearchWizardSelection(origin = "IR", destination = "IR")
        assertNotNull(SearchWizard.validate(1, sel, "fa"))
    }

    @Test
    fun validateAllValid() {
        val sel = SearchWizardSelection(origin = "IR", destination = "TR", categoryId = 1, productType = "x")
        assertNull(SearchWizard.validate(0, sel, "fa"))
        assertNull(SearchWizard.validate(1, sel, "fa"))
        assertNull(SearchWizard.validate(2, sel, "fa"))
        assertNull(SearchWizard.validate(3, sel, "fa"))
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
    fun stepCount() {
        assertEquals(4, SearchWizard.STEP_COUNT)
    }
}
