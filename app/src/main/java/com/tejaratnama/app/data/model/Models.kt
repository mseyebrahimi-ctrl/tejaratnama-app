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

data class Merchant(
    val id: Int,
    val name: String,
    val country: String,
    val city: String,
    val role: String,
    val goods: String,
    val description: String,
    val isDemo: Boolean = true
)

data class TransitRoute(
    val id: Int,
    val name: String,
    val origin: String,
    val destination: String,
    val crossing: String,
    val distanceKm: String,
    val duration: String,
    val activeDeals: Int,
    val shippingCost: String,
    val isDemo: Boolean = true
)

data class TrustInfo(
    val score: Int,
    val commitment: Int,
    val timeliness: Int,
    val review: Int,
    val completedDeals: Int,
    val releasedGuarantees: Int,
    val totalShipments: Int,
    val delayedShipments: Int,
    val reviewCount: Int,
    val isDemo: Boolean = true
)

data class AlertItem(
    val id: Long,
    val title: String,
    val threshold: String,
    val isDemo: Boolean = true
)

data class FavoriteItem(
    val id: Long,
    val title: String,
    val isDemo: Boolean = true
)