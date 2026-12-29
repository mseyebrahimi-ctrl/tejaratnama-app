package com.tejaratnama.app.util

object HelpGuide {
    const val STEP_COUNT = 7

    fun steps(lang: String): List<String> {
        return if (lang == "tr") trSteps else faSteps
    }

    fun installNote(lang: String): String {
        return if (lang == "tr") trInstall else faInstall
    }

    fun demoNote(lang: String): String {
        return if (lang == "tr") trDemo else faDemo
    }

    fun intro(lang: String): String {
        return if (lang == "tr") trIntro else faIntro
    }

    fun title(lang: String): String {
        return if (lang == "tr") trTitle else faTitle
    }

    private val faTitle = "راهنما"
    private val trTitle = "Yardım"

    private val faIntro = "راهنمای سادهٔ استفاده از اپ تجارت‌نما"
    private val trIntro = "TejaratNama uygulaması için basit kullanım rehberi"

    private val faSteps = listOf(
        "۱. کالای مورد نظر را در جست‌وجو وارد کنید یا از دسته‌بندی‌ها انتخاب کنید.",
        "۲. روی کالا کلیک کنید تا صفحه کالا باز شود.",
        "۳. قیمت ایران و ترکیه، قیمت معادل به تومان و اختلاف را ببینید.",
        "۴. گروه فرصت و دلیل آن را در پایین صفحه بخوانید.",
        "۵. هزینه‌های «محاسبه‌نشده» را صفر فرض نکنید.",
        "۶. برای اطلاع از تغییر قیمت، هشدار ثبت کنید.",
        "۷. اطلاعات با برچسب DEMO آزمایشی هستند."
    )

    private val trSteps = listOf(
        "1. Aramaya istediğiniz ürünü yazın veya kategorilerden seçin.",
        "2. Ürüne tıklayın, ürün sayfası açılsın.",
        "3. İran ve Türkiye fiyatlarını, tomuna çevrilmiş fiyatı ve farkı görün.",
        "4. Sayfanın altındaki fırsat grubunu ve nedenini okuyun.",
        "5. \"Hesaplanmamış\" maliyetleri sıfır varsaymayın.",
        "6. Fiyat değişikliğinden haberdar olmak için uyarı kaydedin.",
        "7. DEMO etiketli bilgiler deneme amaçlıdır."
    )

    private val faInstall = "نصب اپ: در مرورگر آدرس را باز کنید و از منوی مرورگر گزینهٔ «Add to Home Screen» را بزنید. (معادل اندرویدی نصب اپ)"
    private val trInstall = "Uygulamayı yükle: Tarayıcıda adresi açın ve tarayıcı menüsünden \"Ana ekrana ekle\" seçeneğine basın. (Android eşdeğeri)"

    private val faDemo = "این نسخهٔ نمونه (DEMO) است و به API واقعی متصل نیست."
    private val trDemo = "Bu sürüm örnek veri (DEMO) kullanır ve gerçek API'ye bağlı değildir."
}
