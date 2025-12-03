package com.pip.transport.core.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 🇵🇪 Colores de Perú - Marca Perú
 * Paleta de colores oficiales inspirada en la identidad visual de Perú
 */

// Colores principales de la bandera
val PeruRed = Color(0xFFDC143C) // Rojo de la bandera peruana (Crimson)
val PeruRedOfficial = Color(0xFFC8102E) // Rojo oficial más intenso
val PeruWhite = Color(0xFFFFFFFF) // Blanco de la bandera

// Variaciones de rojo
val PeruRedLight = Color(0xFFFF6B7D) // Rojo claro
val PeruRedMedium = Color(0xFFB01026) // Rojo medio
val PeruRedDark = Color(0xFF8B0000) // Rojo oscuro
val PeruRedVeryDark = Color(0xFF5A0000) // Rojo muy oscuro

// Colores de acento (inspirados en elementos peruanos)
val PeruGold = Color(0xFFD4AF37) // Dorado peruano
val PeruGoldLight = Color(0xFFFFD700) // Dorado claro
val PeruGoldDark = Color(0xFFB8860B) // Dorado oscuro

// Colores complementarios
val PeruGray = Color(0xFF757575) // Gris neutro
val PeruGrayLight = Color(0xFFF5F5F5) // Gris muy claro
val PeruGrayDark = Color(0xFF444444) // Gris oscuro

// Gradientes para usar en componentes
object PeruGradients {
    // Gradiente rojo-blanco (bandera)
    val RedToWhite = listOf(PeruRed, PeruWhite)
    
    // Gradiente rojo oscuro a claro
    val RedGradient = listOf(PeruRedDark, PeruRed, PeruRedLight)
    
    // Gradiente dorado
    val GoldGradient = listOf(PeruGoldDark, PeruGold, PeruGoldLight)
}

// Colores para estados
object PeruStateColors {
    val Success = Color(0xFF4CAF50) // Verde (mantener para éxito)
    val Warning = PeruGold // Dorado para advertencias
    val Error = PeruRedOfficial // Rojo para errores
    val Info = Color(0xFF2196F3) // Azul para información
}

// Colores para roles (opcional, para diferenciar visualmente)
object PeruRoleColors {
    val Passenger = PeruRed // Pasajero: Rojo
    val Collector = PeruRedMedium // Cobrador: Rojo medio
    val Driver = PeruRedDark // Conductor: Rojo oscuro
    val Admin = PeruGold // Admin: Dorado
}

