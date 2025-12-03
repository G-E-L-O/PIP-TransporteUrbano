package com.pip.transport.core.security.signature

import android.util.Base64
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación de firma digital con RSA-SHA256
 */
@Singleton
class DigitalSignature @Inject constructor() {
    
    companion object {
        private const val ALGORITHM = "SHA256withRSA"
    }
    
    /**
     * Firma datos con clave privada
     */
    fun sign(data: String, privateKey: PrivateKey): String {
        val signature = Signature.getInstance(ALGORITHM)
        signature.initSign(privateKey)
        signature.update(data.toByteArray(Charsets.UTF_8))
        val signatureBytes = signature.sign()
        return Base64.encodeToString(signatureBytes, Base64.NO_WRAP)
    }
    
    /**
     * Verifica firma con clave pública
     */
    fun verify(data: String, signatureString: String, publicKey: PublicKey): Boolean {
        return try {
            val signature = Signature.getInstance(ALGORITHM)
            signature.initVerify(publicKey)
            signature.update(data.toByteArray(Charsets.UTF_8))
            val signatureBytes = Base64.decode(signatureString, Base64.NO_WRAP)
            signature.verify(signatureBytes)
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Genera hash SHA-256 de datos
     */
    fun hash(data: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(data.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashBytes, Base64.NO_WRAP)
    }
}
