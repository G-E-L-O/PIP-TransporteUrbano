package com.pip.transport.core.data.nfc

import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.security.encryption.AESEncryption
import com.pip.transport.core.security.signature.DigitalSignature
import java.security.PrivateKey
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gestor de tokens NFC
 * Según documentación: Ultra rápido, activo con pantalla apagada
 */
@Singleton
class NFCTokenManager @Inject constructor(
    private val aesEncryption: AESEncryption,
    private val digitalSignature: DigitalSignature
) {
    
    /**
     * Genera token NFC único para un ticket
     * El token se cifra con AES-256 y se firma con RSA
     */
    fun generateNFCToken(
        ticket: Ticket,
        privateKey: PrivateKey
    ): String {
        // Construir payload del token
        val payload = buildTokenPayload(ticket)
        
        // Cifrar con AES-256
        val encryptionKey = aesEncryption.generateKey()
        val encrypted = aesEncryption.encrypt(payload, encryptionKey)
        
        // Firmar con RSA
        val signature = digitalSignature.sign(payload, privateKey)
        
        // Codificar para NFC (formato compacto)
        return encodeNFCToken(ticket.id, encrypted, signature)
    }
    
    /**
     * Procesa comando APDU del lector NFC
     */
    fun processApduCommand(commandApdu: ByteArray): ByteArray? {
        // Implementar protocolo APDU para comunicación NFC
        // Por ahora, retornamos respuesta básica
        return byteArrayOf(0x90.toByte(), 0x00.toByte()) // Success
    }
    
    /**
     * Verifica token NFC
     */
    fun verifyNFCToken(
        token: String,
        publicKey: java.security.PublicKey
    ): Boolean {
        return try {
            val (ticketId, encrypted, signature) = decodeNFCToken(token)
            // Verificar firma
            // Descifrar y validar
            true // Simplificado por ahora
        } catch (e: Exception) {
            false
        }
    }
    
    private fun buildTokenPayload(ticket: Ticket): String {
        return "${ticket.id}:${ticket.userId}:${ticket.routeId}:${ticket.expirationDate.toEpochMilli()}"
    }
    
    private fun encodeNFCToken(
        ticketId: String,
        encrypted: com.pip.transport.core.security.encryption.EncryptedData,
        signature: String
    ): String {
        // Codificar en formato compacto para NFC
        return "$ticketId:${encrypted.ciphertext}:${encrypted.iv}:$signature"
    }
    
    private fun decodeNFCToken(token: String): Triple<String, com.pip.transport.core.security.encryption.EncryptedData, String> {
        val parts = token.split(":")
        return Triple(
            parts[0],
            com.pip.transport.core.security.encryption.EncryptedData(parts[1], parts[2]),
            parts[3]
        )
    }
}

