package com.tejaratnama.app.util

import com.tejaratnama.app.data.model.Product

data class SearchWizardSelection(
    val origin: String = "",
    val destination: String = "",
    val categoryId: Int = 0,
    val productType: String = ""
)

object SearchWizard {
    const val STEP_COUNT = 4

    fun stepTitle(lang: String, step: Int): String {
        val fa = lang == "fa"
        return when (step) {
            0 -> if (fa) "کشور مبدأ" else "Menşe ülke"
            1 -> if (fa) "کشور مقصد" else "Hedef ülke"
            2 -> if (fa) "دسته‌بندی" else "Kategori"
            3 -> if (fa) "نوع کالا" else "Ürün türü"
            else -> ""
        }
    }

    fun stepKey(step: Int): String = when (step) {
        0 -> "origin"
        1 -> "destination"
        2 -> "category"
        3 -> "productType"
        else -> ""
    }

    fun validate(step: Int, selection: SearchWizardSelection, lang: String): String? {
        val fa = lang == "fa"
        return when (step) {
            0 -> if (selection.origin.isBlank()) (if (fa) "لطفاً کشور مبدأ را انتخاب کنید." else "Lütfen menşe ülkeyi seçin.") else null
            1 -> {
                if (selection.destination.isBlank()) (if (fa) "لطفاً کشور مقصد را انتخاب کنید." else "Lütfen hedef ülkeyi seçin.")
                else if (selection.destination == selection.origin) (if (fa) "کشور مبدأ و مقصد نمی‌توانند یکسان باشند." else "Menşe ve hedef ülke aynı olamaz.")
                else null
            }
            2 -> if (selection.categoryId <= 0) (if (fa) "لطفاً دسته‌بندی را انتخاب کنید." else "Lütfen kategori seçin.") else null
            3 -> if (selection.productType.isBlank()) (if (fa) "لطفاً نوع کالا را انتخاب کنید." else "Lütfen ürün türünü seçin.") else null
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
