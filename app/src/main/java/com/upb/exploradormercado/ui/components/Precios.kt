package com.upb.exploradormercado.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.model.convertir
import com.upb.exploradormercado.util.comoMoneda

/** "€ 9.19 · Bs 119.40": el precio en USD convertido con las tasas de Frankfurter. */
@Composable
fun PreciosConvertidos(precioUsd: Double, tasas: List<TipoCambio>, modifier: Modifier = Modifier) {
    val texto = tasas.convertir(precioUsd).joinToString("  ·  ") { it.monto.comoMoneda(it.moneda) }
    Text(
        text = texto.ifEmpty { "Sin tipo de cambio" },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/** "beauty" -> "Beauty", "mens-shirts" -> "Mens shirts". */
fun String.comoCategoria(): String =
    replace('-', ' ').replaceFirstChar { it.uppercase() }
