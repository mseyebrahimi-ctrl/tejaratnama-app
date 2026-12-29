package com.tejaratnama.app.util

import com.tejaratnama.app.config.OrgConfig

data class OrgAxis(
    val n: Int,
    val icon: String,
    val title: String,
    val items: List<String>
)

object OrgFacilitation {
    fun axes(lang: String, enabled: Boolean = OrgConfig.ORG_ENABLED): List<OrgAxis> {
        if (!enabled) return emptyList()
        val fa = lang == "fa"
        return if (fa) faAxes() else trAxes()
    }

    fun isList(lang: String): List<String> = if (lang == "fa") listOf(
        "داور منتخب طرفین",
        "ناظر بر روند",
        "تأییدکنندهٔ اصالت مدارک",
        "صدورکنندهٔ رسید رسمی",
        "مجاز به آزادسازی تضمین طبق قوانین سامانه"
    ) else listOf(
        "Taraflarca seçilen hakem",
        "Sürecin denetçisi",
        "Belge orijinalliği onaylayıcısı",
        "Resmi makbuz düzenleyicisi",
        "Sistem kurallarına göre teminat serbest bırakma yetkilisi"
    )

    fun isNotList(lang: String): List<String> = if (lang == "fa") listOf(
        "خریدار یا فروشندهٔ کالا نیست",
        "اگر یکی از طرفین کاملاً ورشکسته شود، سازمان از بودجهٔ دولتی خود تاوان نمی‌پردازد؛ فقط تضمین‌های ثبت‌شده (چک و سپرده) طبق رأی داوری به زیان‌دیده داده می‌شود."
    ) else listOf(
        "Ürünün alıcısı veya satıcısı değildir",
        "Taraflardan biri tamamen iflas ederse, kurum kendi devlet bütçesinden tazminat ödemez; yalnızca tescil edilmiş teminatları (çek ve depozito) tahkim kararına göre mağdura verir."
    )

    private fun faAxes() = listOf(
        OrgAxis(1, "🪪", "احراز هویت و اعتبارسنجی بازرگانان (اعتماد اولیه)", listOf(
            "استعلام کارت بازرگانی و مجوزها: سازمان بررسی می‌کند که آیا شرکت یا تاجر ثبت‌شده، واقعاً در منطقه آزاد یا سرزمین اصلی هویت اقتصادی معتبر و قانونی دارد یا خیر.",
            "جلوگیری از کلاهبرداری: اجازه نمی‌دهد افراد بی‌هویت، کارت‌های اجاره‌ای یا شرکت‌های صوری وارد بخش معاملات تضمینی شوند."
        )),
        OrgAxis(2, "🔐", "بسترسازی و نظارت بر دریافت تضمین‌ها (چک / سپرده)", listOf(
            "تعریف سازوکار قانونی امانت‌داری: سازمان چارچوب حقوقی دریافت چک‌های صیادی تضمینی یا واریز سپرده‌های حسن انجام کار را مشخص می‌کند.",
            "ثبت رسید رسمی: وقتی خریدار و فروشنده تضمین خود را ثبت می‌کنند، سازمان یک کد رهگیری و رسید رسمی ناظر صادر می‌کند که نشان می‌دهد تضمین‌ها نزد سامانه تودیع شده و تا پایان تعهدات قفل است.",
            "عدم دسترسی یک‌طرفه: تضمین‌ها فقط زمانی آزاد می‌شوند که طبق پروتکل سامانه، کالا تحویل شده و رضایت یا انطباق ثبت شود."
        )),
        OrgAxis(3, "📦", "نظارت بر لجستیک و انبارش کالا در منطقه", listOf(
            "رهگیری ورود کالا به مرز/منطقه: چون ماکو هاب ترانزیتی و مرزی (بازرگان و پلدشت) است، سازمان می‌تواند ثبت ورود بار به انبارهای عمومی منطقه یا پایانه‌های گمرکی را در سامانه تأیید کند.",
            "اعلام وصول رسمی بار: به خریدار رسماً اطلاع داده می‌شود که کالا با مشخصات بارنامه وارد حوزه گمرکی منطقه آزاد ماکو شده و آماده ترخیص یا تحویل است."
        )),
        OrgAxis(4, "⚖️", "داوری و حل اختلاف سریع تجاری (بدون کشیده شدن به دادگاه‌های طولانی)", listOf(
            "هیئت داوری تخصصی: اگر اختلافی بین تاجر ایرانی و خارجی/داخلی پیش بیاید (مثلاً مغایرت وزن، تأخیر در ارسال یا کسری بار)، سازمان پرونده را به کمیسیون داوری تجاری منطقه ارجاع می‌دهد.",
            "تصمیم‌گیری بر اساس اسناد ثبت‌شده در سامانه: کارشناس داوری با رجوع به قرارداد اولیه، رسیدهای ورود به انبار و عکس‌های بازرسی، حق را مشخص کرده و دستور آزادسازی یا ضبط بخشی از تضمین (چک/سپرده) را طبق شروط توافق صادر می‌کند."
        )),
        OrgAxis(5, "📄", "صدور اسناد و گواهی‌های تسهیل‌کننده ترخیص", listOf(
            "صدور معرفی‌نامه‌ها یا گواهی‌های مبدأ و ترانزیت داخلی برای بهره‌مندی از مزایای قانونی منطقه آزاد (معافیت‌ها، انبارداری و خدمات گمرکی سریع)."
        ))
    )

    private fun trAxes() = listOf(
        OrgAxis(1, "🪪", "Tüccarların kimlik doğrulaması ve itibar (ilk güven)", listOf(
            "Ticaret sicil ve izinlerin kontrolü: Kurum, şirket veya tüccarın gerçekten serbest bölgede veya ana karada geçerli ve yasal ekonomik kimliği olup olmadığını inceler.",
            "Dolandırıcılığın önlenmesi: Kimliksiz kişilerin, kiralık kartların veya sahte şirketlerin teminatlı işlem bölümüne girmesine izin verilmez."
        )),
        OrgAxis(2, "🔐", "Teminatların (çek / depozito) alınması için altyapı ve denetim", listOf(
            "Yasal emanet mekanizması: Kurum, teminatlı çeklerin veya iyi niyet depozitolarının alınması için hukuki çerçeveyi belirler.",
            "Resmi makbuz kaydı: Alıcı ve satıcı teminatlarını kaydettiğinde, kurum teminatların sistemde tescil edildiğini ve taahhütler bitene kadar kilitli olduğunu gösteren takip kodu ve resmi makbuz verir.",
            "Tek taraflı erişim engeli: Teminatlar yalnızca sistem protokolüne göre ürün teslim edilip onay/kabul kaydedildiğinde serbest bırakılır."
        )),
        OrgAxis(3, "📦", "Bölgede lojistik ve depolama denetimi", listOf(
            "Ürünün gümrük/bölgeye girişinin takibi: Maku transit ve sınır merkezi (Bazargan ve Poldasht) olduğundan kurum, yükün bölge depolarına veya gümrük terminalerine giriş kaydını sistemde onaylayabilir.",
            "Resmi teslim alım bildirimi: Alıcıya, ürünün serbest bölge gümrük alanına konşimento bilgileriyle girdiği ve gümrükleme veya teslim için hazır olduğu resmen bildirilir."
        )),
        OrgAxis(4, "⚖️", "Hızlı ticari tahkim ve uyuşmazlık çözümü (uzun mahkemeler olmadan)", listOf(
            "Uzman tahkim heyeti: İranlı ve yabancı/iç tüccar arasında uyuşmazlık çıkarsa (örn. ağırlık farkı, gönderim gecikmesi veya eksik yük), kurum dosyayı bölgenin ticari tahkim komisyonuna havale eder.",
            "Sistemde kayıtlı belgelere göre karar: Tahkim uzmanı ilk sözleşme, depo giriş makbuzları ve muayene fotoğraflarına bakarak hakkı belirler ve anlaşmaya göre teminatın (çek/depozito) serbest bırakılması veya bir kısmının alınması yönünde emir verir."
        )),
        OrgAxis(5, "📄", "Gümrük kolaylaştırıcı belge ve sertifika düzenlenmesi", listOf(
            "Serbest bölge yasal avantajlarından yararlanmak için (muafiyetler, depolama ve hızlı gümrük hizmetleri) menşe ve iç transit belgeleri veya sertifikaları düzenlenmesi."
        ))
    )
}
