package com.tejaratnama.app

import com.tejaratnama.app.util.HelpGuide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpGuideTest {

    @Test
    fun stepCount() {
        assertEquals(7, HelpGuide.STEP_COUNT)
        assertEquals(7, HelpGuide.steps("fa").size)
        assertEquals(7, HelpGuide.steps("tr").size)
    }

    @Test
    fun persianStepsMatchSite() {
        val expected = listOf(
            "۱. کالای مورد نظر را در جست‌وجو وارد کنید یا از دسته‌بندی‌ها انتخاب کنید.",
            "۲. روی کالا کلیک کنید تا صفحه کالا باز شود.",
            "۳. قیمت ایران و ترکیه، قیمت معادل به تومان و اختلاف را ببینید.",
            "۴. گروه فرصت و دلیل آن را در پایین صفحه بخوانید.",
            "۵. هزینه‌های «محاسبه‌نشده» را صفر فرض نکنید.",
            "۶. برای اطلاع از تغییر قیمت، هشدار ثبت کنید.",
            "۷. اطلاعات با برچسب DEMO آزمایشی هستند."
        )
        assertEquals(expected, HelpGuide.steps("fa"))
    }

    @Test
    fun turkishStepsSeven() {
        val steps = HelpGuide.steps("tr")
        assertEquals(7, steps.size)
        assertTrue(steps.all { it.isNotBlank() })
        assertTrue(steps.first().startsWith("1."))
        assertTrue(steps.last().contains("DEMO"))
    }

    @Test
    fun installNotePresentBothLangs() {
        assertTrue(HelpGuide.installNote("fa").contains("Add to Home Screen"))
        assertTrue(HelpGuide.installNote("tr").contains("Ana ekrana ekle"))
        assertTrue(HelpGuide.installNote("fa").isNotBlank())
        assertTrue(HelpGuide.installNote("tr").isNotBlank())
    }

    @Test
    fun demoNotePresentBothLangs() {
        assertTrue(HelpGuide.demoNote("fa").contains("DEMO"))
        assertTrue(HelpGuide.demoNote("tr").contains("DEMO"))
    }

    @Test
    fun titleAndIntroPresent() {
        assertEquals("راهنما", HelpGuide.title("fa"))
        assertEquals("Yardım", HelpGuide.title("tr"))
        assertTrue(HelpGuide.intro("fa").isNotBlank())
        assertTrue(HelpGuide.intro("tr").isNotBlank())
    }
}
