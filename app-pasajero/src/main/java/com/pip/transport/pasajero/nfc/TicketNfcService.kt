package com.pip.transport.pasajero.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import com.pip.transport.core.data.nfc.NFCTokenManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Servicio NFC Host Card Emulation (HCE)
 * Según documentación: Ultra rápido, activo aún con pantalla apagada
 */
@AndroidEntryPoint
class TicketNfcService : HostApduService() {
    
    @Inject
    lateinit var nfcTokenManager: NFCTokenManager
    
    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu == null) {
            return STATUS_UNKNOWN
        }
        
        return try {
            // Procesar comando APDU del lector NFC
            val response = nfcTokenManager.processApduCommand(commandApdu)
            response ?: STATUS_UNKNOWN
        } catch (e: Exception) {
            STATUS_UNKNOWN
        }
    }
    
    override fun onDeactivated(reason: Int) {
        // NFC desactivado
    }
    
    companion object {
        // Status codes ISO 7816
        private val STATUS_SUCCESS = byteArrayOf(0x90.toByte(), 0x00.toByte())
        private val STATUS_UNKNOWN = byteArrayOf(0x6F.toByte(), 0x00.toByte())
    }
}

