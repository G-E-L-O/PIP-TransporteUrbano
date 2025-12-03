package com.pip.transport.core.data.offline

import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.security.signature.DigitalSignature
import java.security.PrivateKey
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generador de código corto offline (6 dígitos)
 * Funciona 100% offline según documentación
 * Para celulares sin NFC o cámara defectuosa
 */
@Singleton
class OfflineCodeGenerator @Inject constructor(
    private val digitalSignature: DigitalSignature
) {
    
    companion object {
        // Código de 6 dígitos según documentación
        private const val CODE_LENGTH = 6
        // Duración del código: 1 hora (ajustable)
        private const val CODE_VALIDITY_MS = 3_600_000L
    }
    
    /**
     * Genera código offline de 6 dígitos para un ticket
     * El código se genera basado en:
     * - Ticket ID
     * - Timestamp de generación
     * - Firma digital
     * 
     * Funciona offline porque el cobrador puede validarlo
     * comparando con una lista de códigos válidos pre-descargados
     */
    fun generateOfflineCode(
        ticket: Ticket,
        privateKey: PrivateKey
    ): String {
        // Generar timestamp de generación
        val generationTime = System.currentTimeMillis()
        
        // Construir payload: ticketId:generationTime:userId
        val payload = "${ticket.id}:$generationTime:${ticket.userId}"
        
        // Firmar payload
        val signature = digitalSignature.sign(payload, privateKey)
        
        // Generar hash corto (primeros 6 caracteres del hash)
        val hash = digitalSignature.hash(payload + signature)
        val shortHash = hash.take(CODE_LENGTH)
        
        // Convertir a código numérico de 6 dígitos
        val numericCode = convertToNumericCode(shortHash)
        
        return numericCode
    }
    
    /**
     * Verifica un código offline
     * En modo offline, el cobrador tiene una lista de códigos válidos
     * pre-descargados para el turno actual
     */
    fun verifyOfflineCode(
        code: String,
        ticketId: String,
        publicKey: java.security.PublicKey
    ): Boolean {
        // En modo offline, la validación se hace comparando con
        // lista de códigos válidos pre-descargados
        // Esta función puede usarse para validación online
        
        // Por ahora, retornamos true si el código tiene el formato correcto
        return code.length == CODE_LENGTH && code.all { it.isDigit() }
    }
    
    /**
     * Convierte hash hexadecimal a código numérico de 6 dígitos
     */
    private fun convertToNumericCode(hash: String): String {
        // Convertir caracteres hexadecimales a números
        val numeric = hash.map { char ->
            when {
                char.isDigit() -> char
                char in 'a'..'f' -> ((char - 'a' + 10) % 10).toString()
                char in 'A'..'F' -> ((char - 'A' + 10) % 10).toString()
                else -> '0'
            }
        }.joinToString("")
        
        // Asegurar que tenga exactamente 6 dígitos
        return numeric.take(CODE_LENGTH).padStart(CODE_LENGTH, '0')
    }
    
    /**
     * Genera lista de códigos offline para sincronización
     * El cobrador descarga esta lista al inicio del turno
     */
    fun generateOfflineCodeList(
        tickets: List<Ticket>,
        privateKey: PrivateKey
    ): Map<String, String> {
        return tickets.associate { ticket ->
            ticket.id to generateOfflineCode(ticket, privateKey)
        }
    }
}

