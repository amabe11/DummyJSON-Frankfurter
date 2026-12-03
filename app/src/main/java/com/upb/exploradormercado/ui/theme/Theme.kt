package com.upb.exploradormercado.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = AzulUpb,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulUpbOscuro,
    secondary = AmarilloUpb,
    onSecondary = AzulUpbOscuro,
    secondaryContainer = AmarilloClaro,
    onSecondaryContainer = AzulUpbOscuro
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulClaro,
    onPrimary = AzulUpbOscuro,
    primaryContainer = AzulUpb,
    onPrimaryContainer = Color.White,
    secondary = AmarilloUpb,
    onSecondary = AzulUpbOscuro,
    secondaryContainer = Color(0xFF5C4600),
    onSecondaryContainer = AmarilloClaro
)

@Composable
fun ExploradorMercadoTheme(
    oscuro: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
        content = content
    )
}
