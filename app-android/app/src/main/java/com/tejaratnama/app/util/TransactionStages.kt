package com.tejaratnama.app.util

import com.tejaratnama.app.data.model.TransactionStatus

object TransactionStages {
    val ordered: List<TransactionStatus> = listOf(
        TransactionStatus.AGREEMENT,
        TransactionStatus.GUARANTEE,
        TransactionStatus.SHIPMENT,
        TransactionStatus.DELIVERY,
        TransactionStatus.RELEASE
    )

    fun index(status: TransactionStatus): Int = ordered.indexOf(status)

    fun next(status: TransactionStatus): TransactionStatus? {
        val i = index(status)
        return if (i in 0 until ordered.lastIndex) ordered[i + 1] else null
    }

    fun isFinal(status: TransactionStatus): Boolean = status == TransactionStatus.RELEASE

    fun count(): Int = ordered.size
}
