package com.tejaratnama.app.data.service

import com.tejaratnama.app.data.model.AlertItem
import com.tejaratnama.app.data.model.FavoriteItem
import com.tejaratnama.app.data.model.Merchant
import com.tejaratnama.app.data.model.TransitRoute
import com.tejaratnama.app.data.model.TrustInfo

object DemoData {
    val merchants: List<Merchant> = listOf(
        Merchant(1, "علی رضایی", "ایران", "تبریز", "صادرکننده", "میوه و تره‌بار، خشکبار", "صادرکننده محصولات کشاورزی"),
        Merchant(2, "فاطمه کریمی", "ایران", "تهران", "واردکننده", "ماشین‌آلات صنعتی", "واردکننده ماشین‌آلات"),
        Merchant(3, "Mehmet Yılmaz", "ترکیه", "استانبول", "صادرکننده", "پارچه و نساجی", "صادرکننده پارچه"),
        Merchant(4, "Ayşe Demir", "ترکیه", "آنکارا", "واردکننده", "قطعات الکترونیک", "واردکننده قطعات"),
        Merchant(5, "حسن احمدی", "ایران", "ماکو", "صادرکننده", "کالاهای منطقه آزاد", "فعال در منطقه آزاد ماکو"),
        Merchant(6, "Zeynep Kaya", "ترکیه", "ازمیر", "صادرکننده", "زیتون و روغن زیتون", "صادرکننده محصولات کشاورزی"),
        Merchant(7, "رضا مرادی", "ایران", "مشهد", "واردکننده", "پوشاک", "واردکننده پوشاک"),
        Merchant(8, "Can Öztürk", "ترکیه", "بورسا", "صادرکننده", "قطعات خودرو", "صادرکننده قطعات خودرو")
    )

    val transitRoutes: List<TransitRoute> = listOf(
        TransitRoute(1, "رازی-خوی", "ایران (خوی)", "ترکیه", "رازی-خوی", "120 km", "3 ساعت", 1, "۲۵۰"),
        TransitRoute(2, "بازرگان-ماکو", "ایران (ماکو)", "ترکیه", "بازرگان-ماکو", "90 km", "2.5 ساعت", 0, "—")
    )

    val trust: TrustInfo = TrustInfo(
        score = 30, commitment = 0, timeliness = 50, review = 50,
        completedDeals = 0, releasedGuarantees = 0, totalShipments = 0,
        delayedShipments = 0, reviewCount = 0
    )

    fun defaultAlerts(): List<AlertItem> = emptyList()
    fun defaultFavorites(): List<FavoriteItem> = emptyList()
}