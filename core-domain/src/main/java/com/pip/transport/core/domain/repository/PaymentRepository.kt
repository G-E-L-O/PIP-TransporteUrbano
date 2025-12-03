package com.pip.transport.core.domain.repository

import com.pip.transport.core.domain.model.Payment
import com.pip.transport.core.domain.model.PaymentMethod
import com.pip.transport.core.domain.model.Refund
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    suspend fun processPayment(
        userId: String,
        amount: Double,
        method: PaymentMethod,
        ticketId: String?
    ): Result<Payment>
    
    suspend fun getPaymentStatus(paymentId: String): Result<Payment>
    fun getPaymentHistory(userId: String): Flow<List<Payment>>
    
    suspend fun requestRefund(
        ticketId: String,
        userId: String,
        reason: String
    ): Result<Refund>
    
    suspend fun processRefund(refundId: String): Result<Refund>
    fun getRefunds(userId: String): Flow<List<Refund>>
    
    suspend fun calculateRefundAmount(
        ticketId: String,
        stopUsedId: String
    ): Result<Double>
    
    suspend fun integrateYape(userId: String, phoneNumber: String): Result<Unit>
    suspend fun integratePlin(userId: String, phoneNumber: String): Result<Unit>
}
