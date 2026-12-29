package com.tejaratnama.app.data.service

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.tejaratnama.app.data.model.Transaction
import com.tejaratnama.app.data.model.TransactionStatus
import com.tejaratnama.app.data.repository.TransactionRepository
import com.tejaratnama.app.util.TransactionStages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class LocalTransactionRepository(private val context: Context) : TransactionRepository {
    private val prefs: SharedPreferences = try {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        EncryptedSharedPreferences.create(
            "tejaratnama_transactions",
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        context.getSharedPreferences("tejaratnama_transactions", Context.MODE_PRIVATE)
    }
    private val key = "transactions"

    override suspend fun all(): List<Transaction> = withContext(Dispatchers.IO) {
        load()
    }

    override suspend fun create(
        productName: String,
        quantity: String,
        price: String,
        originCountry: String,
        deliveryLocation: String
    ): Transaction = withContext(Dispatchers.IO) {
        val list = load().toMutableList()
        val tx = Transaction(
            id = System.currentTimeMillis(),
            productName = productName,
            quantity = quantity,
            price = price,
            originCountry = originCountry,
            deliveryLocation = deliveryLocation,
            status = TransactionStatus.AGREEMENT,
            isDemo = true
        )
        list.add(tx)
        save(list)
        tx
    }

    override suspend fun advance(id: Long): Transaction? = withContext(Dispatchers.IO) {
        val list = load().toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return@withContext null
        val current = list[idx]
        val next = TransactionStages.next(current.status) ?: return@withContext current
        val updated = current.copy(status = next)
        list[idx] = updated
        save(list)
        updated
    }

    private fun load(): List<Transaction> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Transaction(
                    id = o.getLong("id"),
                    productName = o.getString("productName"),
                    quantity = o.getString("quantity"),
                    price = o.getString("price"),
                    originCountry = o.getString("originCountry"),
                    deliveryLocation = o.getString("deliveryLocation"),
                    status = TransactionStatus.valueOf(o.getString("status")),
                    isDemo = o.optBoolean("isDemo", true)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(list: List<Transaction>) {
        val arr = JSONArray()
        list.forEach { tx ->
            val o = JSONObject()
            o.put("id", tx.id)
            o.put("productName", tx.productName)
            o.put("quantity", tx.quantity)
            o.put("price", tx.price)
            o.put("originCountry", tx.originCountry)
            o.put("deliveryLocation", tx.deliveryLocation)
            o.put("status", tx.status.name)
            o.put("isDemo", tx.isDemo)
            arr.put(o)
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }
}
