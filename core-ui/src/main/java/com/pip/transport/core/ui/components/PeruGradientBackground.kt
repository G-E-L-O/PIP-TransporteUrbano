package com.pip.transport.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.pip.transport.core.ui.theme.PeruRed
import com.pip.transport.core.ui.theme.PeruWhite

/**
 * Fondo con gradiente inspirado en los colores de Perú
 * Crea un efecto visual elegante con rojo y blanco
 */
@Composable
fun PeruGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        PeruRed.copy(alpha = 0.1f), // Rojo muy suave
                        MaterialTheme.colorScheme.background,
                        PeruWhite.copy(alpha = 0.05f) // Blanco muy suave
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1000f)
                )
            )
    ) {
        content()
    }
}

/**
 * Fondo con patrón de bandera peruana (sutil)
 */
@Composable
fun PeruFlagBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PeruRed.copy(alpha = 0.05f), // Banda roja superior (muy sutil)
                        MaterialTheme.colorScheme.background, // Centro blanco
                        PeruRed.copy(alpha = 0.05f) // Banda roja inferior (muy sutil)
                    )
                )
            )
    ) {
        content()
    }
}

