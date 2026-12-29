package com.tejaratnama.app.util

import com.tejaratnama.app.data.model.Product

data class SearchWizardSelection(
    val categoryId: Int = 0,
    val productType: String = "",
    val brand: String = "",
    val spec: String = "",
    val market: String = "",
    val purchaseType: String = "",
    val consumption: String = "",
    val quantity: String = "",
    val budget: String = ""
)

object SearchWizard {
    const val STEP_COUNT = 9

    val STEP_KEYS = arrayOf(
        "category_id", "product_type", "brand_id", "spec",
        "market", "purchase_type", "consumption", "quantity", "budget"
    )

    fun stepKey(step: Int): String =
        if (step in STEP_KEYS.indices) STEP_KEYS[step] else ""

    fun stepTitle(lang: String, step: Int): String {
        val fa = lang == "fa"
        val faTitles = arrayOf(
            "دسته‌بندی", "نوع کالا", "برند", "مشخصات/سایز",
            "بازار هدف", "نوع خرید", "مصرف نهایی", "تیراژ", "سقف بودجه"
        )
        val trTitles = arrayOf(
            "Kategori", "Ürün türü", "Marka", "Özellik/Boyut",
            "Hedef pazar", "Alım türü", "Son kullanım", "Adet/Miktar", "Bütçe üst sınırı"
        )
        val titles = if (fa) faTitles else trTitles
        return if (step in titles.indices) titles[step] else ""
    }

    fun stepTitleFa(step: Int): String = stepTitle("fa", step)

    fun validate(step: Int, selection: SearchWizardSelection, lang: String): String? {
        val fa = lang == "fa"
        val msg = if (fa) "لطفاً یک گزینه انتخاب کنید." else "Lütfen bir seçenek seçin."
        return when (step) {
            0 -> if (selection.categoryId <= 0) msg else null
            1 -> if (selection.productType.isBlank()) msg else null
            2 -> if (selection.brand.isBlank()) msg else null
            3 -> if (selection.spec.isBlank()) msg else null
            4 -> if (selection.market.isBlank()) msg else null
            5 -> if (selection.purchaseType.isBlank()) msg else null
            6 -> if (selection.consumption.isBlank()) msg else null
            7 -> if (selection.quantity.isBlank()) msg else null
            8 -> if (selection.budget.isBlank()) msg else null
            else -> null
        }
    }

    fun canAdvance(step: Int, selection: SearchWizardSelection): Boolean =
        validate(step, selection, "fa") == null

    fun filterProducts(
        products: List<Product>,
        selection: SearchWizardSelection
    ): List<Product> {
        return products.filter { p ->
            (selection.categoryId <= 0 || p.categoryId == selection.categoryId) &&
                (selection.productType.isBlank() || p.nameFa.contains(selection.productType, ignoreCase = true) ||
                    p.nameTr.contains(selection.productType, ignoreCase = true) ||
                    p.brand.contains(selection.productType, ignoreCase = true))
        }
    }
}
