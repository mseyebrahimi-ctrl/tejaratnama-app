package com.tejaratnama.app.data.service

import com.tejaratnama.app.data.model.Category
import com.tejaratnama.app.data.model.MarketOpportunity
import com.tejaratnama.app.data.model.Product

interface MarketplaceService {
    suspend fun getCategories(): List<Category>
    suspend fun getProducts(categoryId: Int? = null): List<Product>
    suspend fun getProduct(id: Int): Product?
    suspend fun getOpportunities(): List<MarketOpportunity>
    suspend fun getExchangeRateTryToToman(): Double
}
