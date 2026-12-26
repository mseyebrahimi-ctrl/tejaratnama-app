package com.tejaratnama.app.data.repository

import com.tejaratnama.app.data.model.Category
import com.tejaratnama.app.data.model.MarketOpportunity
import com.tejaratnama.app.data.model.Product
import com.tejaratnama.app.data.service.MarketplaceService

class MarketRepository(private val service: MarketplaceService) {
    suspend fun categories(): List<Category> = service.getCategories()
    suspend fun products(categoryId: Int? = null): List<Product> = service.getProducts(categoryId)
    suspend fun product(id: Int): Product? = service.getProduct(id)
    suspend fun opportunities(): List<MarketOpportunity> = service.getOpportunities()
    suspend fun exchangeRate(): Double = service.getExchangeRateTryToToman()
}
