package com.tejaratnama.app.data.repository

import com.tejaratnama.app.data.model.Transaction
import com.tejaratnama.app.data.model.TransactionStatus

interface TransactionRepository {
    suspend fun all(): List<Transaction>
    suspend fun create(
        productName: String,
        quantity: String,
        price: String,
        originCountry: String,
        deliveryLocation: String
    ): Transaction
    suspend fun advance(id: Long): Transaction?
}