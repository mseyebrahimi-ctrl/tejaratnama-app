package com.tejaratnama.app.data.service

import android.content.Context
import com.tejaratnama.app.data.model.Category
import com.tejaratnama.app.data.model.MarketOpportunity
import com.tejaratnama.app.data.model.Product
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class RemoteMarketService(private val context: Context) : MarketplaceService {

    private fun base(): String = ApiConfig.getBaseUrl(context)

    private fun get(path: String): JSONObject? {
        val url = base() + path
        if (base().isBlank()) return null
        return try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            val code = conn.responseCode
            if (code !in 200..299) return null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text)
        } catch (e: Exception) {
            null
        }
    }

    private fun getArray(path: String): JSONArray? {
        val url = base() + path
        if (base().isBlank()) return null
        return try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            val code = conn.responseCode
            if (code !in 200..299) return null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            JSONArray(text)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getCategories(): List<Category> {
        val arr = getArray("/api/categories") ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Category(
                id = o.optInt("id", i + 1),
                nameFa = o.optString("name_fa", o.optString("nameFa", "")),
                nameTr = o.optString("name_tr", o.optString("nameTr", "")),
                slug = o.optString("slug", "")
            )
        }
    }

    override suspend fun getProducts(categoryId: Int?): List<Product> {
        val path = if (categoryId != null) "/api/products?category_id=$categoryId" else "/api/products"
        val arr = getArray(path) ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Product(
                id = o.optInt("id", i + 1),
                nameFa = o.optString("name_fa", o.optString("nameFa", "")),
                nameTr = o.optString("name_tr", o.optString("nameTr", "")),
                brand = o.optString("brand", ""),
                categoryId = o.optInt("category_id", o.optInt("categoryId", 0)),
                model = if (o.has("model") && !o.isNull("model")) o.optString("model") else null,
                iranPrice = o.optDouble("iran_price", o.optDouble("iranPrice", 0.0)),
                turkeyPrice = o.optDouble("turkey_price", o.optDouble("turkeyPrice", 0.0)),
                inStock = o.optBoolean("in_stock", o.optBoolean("inStock", true)),
                isDemo = false
            )
        }
    }

    override suspend fun getProduct(id: Int): Product? = getProducts().firstOrNull { it.id == id }

    override suspend fun getOpportunities(): List<MarketOpportunity> {
        val arr = getArray("/api/opportunities") ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            MarketOpportunity(
                id = o.optInt("id", i + 1),
                titleFa = o.optString("title_fa", o.optString("titleFa", "")),
                titleTr = o.optString("title_tr", o.optString("titleTr", "")),
                goods = o.optString("goods", ""),
                quantity = o.optString("quantity", ""),
                price = o.optString("price", ""),
                currency = o.optString("currency", ""),
                country = o.optString("country", ""),
                city = o.optString("city", ""),
                isDemo = false
            )
        }
    }

    override suspend fun getExchangeRateTryToToman(): Double {
        val o = get("/api/exchange-rates/active") ?: get("/api/exchange-rates/active/status")
        return o?.optDouble("rate", 12000.0) ?: 12000.0
    }

    suspend fun fetchCompare(productId: Int): JSONObject? {
        if (base().isBlank()) return null
        return try {
            val conn = URL(base() + "/api/dashboard/compare/$productId").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            if (conn.responseCode !in 200..299) return null
            JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } catch (e: Exception) {
            null
        }
    }

    suspend fun fetchRateStatus(): JSONObject? {
        if (base().isBlank()) return null
        return try {
            val conn = URL(base() + "/api/exchange-rates/active/status").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            if (conn.responseCode !in 200..299) return null
            JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } catch (e: Exception) {
            null
        }
    }
}
