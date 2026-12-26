package com.tejaratnama.app.data.model

data class Category(
    val id: Int,
    val nameFa: String,
    val nameTr: String,
    val slug: String
) {
    fun name(lang: String): String = if (lang == "fa") nameFa else nameTr
}

data class Product(
    val id: Int,
    val nameFa: String,
    val nameTr: String,
    val brand: String,
    val categoryId: Int,
    val model: String?,
    val iranPrice: Double,
    val turkeyPrice: Double,
    val inStock: Boolean = true,
    val isDemo: Boolean = true
) {
    fun name(lang: String): String = if (lang == "fa") nameFa else nameTr
}

data class MarketOpportunity(
    val id: Int,
    val titleFa: String,
    val titleTr: String,
    val goods: String,
    val quantity: String,
    val price: String,
    val currency: String,
    val country: String,
    val city: String,
    val isDemo: Boolean = true
) {
    fun title(lang: String): String = if (lang == "fa") titleFa else titleTr
}

enum class TransactionStatus {
    AGREEMENT,
    GUARANTEE,
    SHIPMENT,
    DELIVERY,
    RELEASE
}

data class Transaction(
    val id: Long,
    val productName: String,
    val quantity: String,
    val price: String,
    val originCountry: String,
    val deliveryLocation: String,
    val status: TransactionStatus,
    val isDemo: Boolean = true
)
