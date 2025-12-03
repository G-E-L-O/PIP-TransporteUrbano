package com.pip.transport.core.data.payment

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Integración con Yape y Plin para pagos
 * Según documentación: Depósito automático a cuenta del conductor
 */
@Singleton
class YapePlinIntegration @Inject constructor() {
    
    /**
     * Procesa pago con Yape
     */
    suspend fun processYapePayment(
        amount: Double,
        merchantId: String,
        conductorYapeNumber: String,
        description: String
    ): PaymentResult {
        // TODO: Integración real con API de Yape
        // Por ahora retornamos éxito simulado
        return PaymentResult.Success(
            transactionId = generateTransactionId(),
            amount = amount,
            method = PaymentMethod.YAPE,
            timestamp = System.currentTimeMillis()
        )
    }
    
    /**
     * Procesa pago con Plin
     */
    suspend fun processPlinPayment(
        amount: Double,
        apiKey: String,
        conductorPlinNumber: String,
        description: String
    ): PaymentResult {
        // TODO: Integración real con API de Plin
        // Por ahora retornamos éxito simulado
        return PaymentResult.Success(
            transactionId = generateTransactionId(),
            amount = amount,
            method = PaymentMethod.PLIN,
            timestamp = System.currentTimeMillis()
        )
    }
    
    /**
     * Distribuye pago según reglas de reparto
     * Según documentación:
     * - % al conductor
     * - % al cobrador
     * - % a la empresa
     * - % al dueño del bus
     */
    suspend fun distributePayment(
        totalAmount: Double,
        distribution: PaymentDistribution
    ): DistributionResult {
        val conductorAmount = totalAmount * distribution.driverPercentage / 100.0
        val collectorAmount = totalAmount * distribution.collectorPercentage / 100.0
        val companyAmount = totalAmount * distribution.companyPercentage / 100.0
        val ownerAmount = totalAmount * distribution.ownerPercentage / 100.0
        
        // Verificar que sume 100%
        val total = conductorAmount + collectorAmount + companyAmount + ownerAmount
        if (Math.abs(total - totalAmount) > 0.01) {
            return DistributionResult.Error("Los porcentajes no suman 100%")
        }
        
        return DistributionResult.Success(
            conductorAmount = conductorAmount,
            collectorAmount = collectorAmount,
            companyAmount = companyAmount,
            ownerAmount = ownerAmount
        )
    }
    
    private fun generateTransactionId(): String {
        return "TXN_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }
}

/**
 * Método de pago
 */
enum class PaymentMethod {
    YAPE,
    PLIN,
    WALLET,
    CASH
}

/**
 * Resultado de pago
 */
sealed class PaymentResult {
    data class Success(
        val transactionId: String,
        val amount: Double,
        val method: PaymentMethod,
        val timestamp: Long
    ) : PaymentResult()
    
    data class Error(val message: String) : PaymentResult()
}

/**
 * Distribución de pago
 */
data class PaymentDistribution(
    val driverPercentage: Double,      // % al conductor
    val collectorPercentage: Double,   // % al cobrador
    val companyPercentage: Double,     // % a la empresa
    val ownerPercentage: Double        // % al dueño
) {
    init {
        require(
            (driverPercentage + collectorPercentage + companyPercentage + ownerPercentage) == 100.0
        ) { "Los porcentajes deben sumar 100%" }
    }
}

/**
 * Resultado de distribución
 */
sealed class DistributionResult {
    data class Success(
        val conductorAmount: Double,
        val collectorAmount: Double,
        val companyAmount: Double,
        val ownerAmount: Double
    ) : DistributionResult()
    
    data class Error(val message: String) : DistributionResult()
}

