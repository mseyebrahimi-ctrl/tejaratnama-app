package com.tejaratnama.app

import com.tejaratnama.app.data.model.TransactionStatus
import com.tejaratnama.app.util.TransactionStages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionStagesTest {
    @Test
    fun stagesInOrder() {
        assertEquals(5, TransactionStages.count())
        assertEquals(TransactionStatus.AGREEMENT, TransactionStages.ordered.first())
        assertEquals(TransactionStatus.RELEASE, TransactionStages.ordered.last())
    }

    @Test
    fun nextStageProgression() {
        assertEquals(TransactionStatus.GUARANTEE, TransactionStages.next(TransactionStatus.AGREEMENT))
        assertEquals(TransactionStatus.SHIPMENT, TransactionStages.next(TransactionStatus.GUARANTEE))
        assertEquals(TransactionStatus.DELIVERY, TransactionStages.next(TransactionStatus.SHIPMENT))
        assertEquals(TransactionStatus.RELEASE, TransactionStages.next(TransactionStatus.DELIVERY))
    }

    @Test
    fun finalStageHasNoNext() {
        assertNull(TransactionStages.next(TransactionStatus.RELEASE))
        assertEquals(true, TransactionStages.isFinal(TransactionStatus.RELEASE))
    }
}
