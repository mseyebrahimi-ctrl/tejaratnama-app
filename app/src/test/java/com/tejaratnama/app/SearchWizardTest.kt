package com.tejaratnama.app

import com.tejaratnama.app.util.SearchWizard
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchWizardTest {
    @Test
    fun stepCount() {
        assertEquals(9, SearchWizard.STEP_COUNT)
    }
}
