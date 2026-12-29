package com.tejaratnama.app.data.service

import android.content.Context
import com.tejaratnama.app.data.model.Category
import com.tejaratnama.app.data.model.MarketOpportunity
import com.tejaratnama.app.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class LocalDemoService(private val context: Context) : MarketplaceService {
    private suspend fun root(): JSONObject = withContext(Dispatchers.IO) {
        context.assets.open("demo_data.json").bufferedReader().use { reader ->
            JSONObject(reader.readText())
        }
    }

    override suspend fun getCategories(): List<Category> = withContext(Dispatchers.IO) {
        val arr = root().getJSONArray("categories")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Category(
                id = o.getInt("id"),
                nameFa = o.getString("nameFa"),
                nameTr = o.getString("nameTr"),
                slug = o.getString("slug")
            )
        }
    }

    override suspend fun getProducts(categoryId: Int?): List<Product> = withContext(Dispatchers.IO) {
        val arr = root().getJSONArray("products")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Product(
                id = o.getInt("id"),
                nameFa = o.getString("nameFa"),
                nameTr = o.getString("nameTr"),
                brand = o.getString("brand"),
                categoryId = o.getInt("categoryId"),
                model = if (o.has("model") && !o.isNull("model")) o.optString("model") else null,
                iranPrice = o.getDouble("iranPrice"),
                turkeyPrice = o.getDouble("turkeyPrice"),
                inStock = o.optBoolean("inStock", true),
                isDemo = true
            )
        }.filter { categoryId == null || it.categoryId == categoryId }
    }

    override suspend fun getProduct(id: Int): Product? = getProducts().firstOrNull { it.id == id }

    override suspend fun getOpportunities(): List<MarketOpportunity> = withContext(Dispatchers.IO) {
        val arr = root().getJSONArray("opportunities")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            MarketOpportunity(
                id = o.getInt("id"),
                titleFa = o.getString("titleFa"),
                titleTr = o.getString("titleTr"),
                goods = o.getString("goods"),
                quantity = o.getString("quantity"),
                price = o.getString("price"),
                currency = o.getString("currency"),
                country = o.getString("country"),
                city = o.getString("city"),
                isDemo = true
            )
        }
    }

    override suspend fun getExchangeRateTryToToman(): Double = withContext(Dispatchers.IO) {
        root().optDouble("exchangeRate", 12000.0)
    }
}
