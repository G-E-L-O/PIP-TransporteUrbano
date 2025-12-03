package com.pip.transport.core.data.qr

import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.security.signature.DigitalSignature
import java.security.PrivateKey
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay

/**
 * Generador de QR dinámico que cambia cada 10-15 segundos
 * Según documentación: QR dinámico con timestamp y firma digital RSA
 */
@Singleton
class DynamicQRGenerator @Inject constructor(
    private val digitalSignature: DigitalSignature
) {
    
    companion object {
        // Intervalo de regeneración: 12 segundos (entre 10-15 según doc)
        private const val QR_REFRESH_INTERVAL_MS = 12_000L
        // Ventana de validez: 15 segundos
        private const val QR_VALIDITY_WINDOW_MS = 15_000L
    }
    
    /**
     * Genera un QR dinámico para un ticket
     * Formato: ticketId:timestamp:userId:signature
     */
    fun generateQR(
        ticket: Ticket,
        timestamp: Long = System.currentTimeMillis(),
        privateKey: PrivateKey
    ): String {
        // Construir payload: ticketId:timestamp:userId
        val payload = buildPayload(ticket.id, ticket.userId, timestamp)
        
        // Firmar payload con RSA
        val signature = digitalSignature.sign(payload, privateKey)
        
        // Generar hash SHA-256 del payload
        val hash = digitalSignature.hash(payload)
        
        // Codificar en formato compacto para QR
        val qrData = "$payload:$signature:$hash"
        
        return Base64.getEncoder().encodeToString(qrData.toByteArray())
    }
    
    /**
     * Genera un flujo continuo de QR codes que se regeneran cada 12 segundos
     */
    fun generateDynamicQRFlow(
        ticket: Ticket,
        privateKey: PrivateKey
    ): Flow<String> = flow {
        while (true) {
            val qrCode = generateQR(ticket, System.currentTimeMillis(), privateKey)
            emit(qrCode)
            delay(QR_REFRESH_INTERVAL_MS)
        }
    }
    
    /**
     * Verifica si un QR code es válido
     */
    fun verifyQR(
        qrData: String,
        publicKey: java.security.PublicKey,
        maxAgeMs: Long = QR_VALIDITY_WINDOW_MS
    ): QRVerificationResult {
        return try {
            val decoded = String(Base64.getDecoder().decode(qrData))
            val parts = decoded.split(":")
            
            if (parts.size < 4) {
                return QRVerificationResult.Invalid("Formato inválido")
            }
            
            val payload = "${parts[0]}:${parts[1]}:${parts[2]}"
            val signature = parts[3]
            val hash = if (parts.size > 4) parts[4] else null
            
            // Verificar firma
            val signatureValid = digitalSignature.verify(payload, signature, publicKey)
            if (!signatureValid) {
                return QRVerificationResult.Invalid("Firma inválida")
            }
            
            // Verificar hash si está presente
            if (hash != null) {
                val expectedHash = digitalSignature.hash(payload)
                if (hash != expectedHash) {
                    return QRVerificationResult.Invalid("Hash inválido")
                }
            }
            
            // Extraer timestamp y verificar validez temporal
            val timestamp = parts[1].toLongOrNull()
            if (timestamp == null) {
                return QRVerificationResult.Invalid("Timestamp inválido")
            }
            
            val currentTime = System.currentTimeMillis()
            val age = currentTime - timestamp
            
            if (age > maxAgeMs) {
                return QRVerificationResult.Expired(age)
            }
            
            // QR válido
            QRVerificationResult.Valid(
                ticketId = parts[0],
                userId = parts[2],
                timestamp = timestamp,
                age = age
            )
        } catch (e: Exception) {
            QRVerificationResult.Invalid("Error al decodificar: ${e.message}")
        }
    }
    
    private fun buildPayload(ticketId: String, userId: String, timestamp: Long): String {
        return "$ticketId:$timestamp:$userId"
    }
}

/**
 * Resultado de verificación de QR
 */
sealed class QRVerificationResult {
    data class Valid(
        val ticketId: String,
        val userId: String,
        val timestamp: Long,
        val age: Long
    ) : QRVerificationResult()
    
    data class Expired(val age: Long) : QRVerificationResult()
    data class Invalid(val reason: String) : QRVerificationResult()
}

