package com.upb.exploradormercado.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.ui.theme.AmarilloUpb
import com.upb.exploradormercado.ui.theme.RojoFavorito
import com.upb.exploradormercado.ui.theme.VerdeDescuento
import com.upb.exploradormercado.util.comoMoneda
import java.util.Locale

/** Tarjeta de un producto: imagen, nombre, categoria, calificacion y precio en USD, EUR y BOB. */
@Composable
fun ProductoCard(
    producto: ProductoResumen,
    tasas: List<TipoCambio>,
    esFavorito: Boolean,
    onClick: () -> Unit,
    onFavoritoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = producto.miniaturaUrl,
                contentDescription = producto.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = producto.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(producto.categoria.comoCategoria(), producto.marca).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = AmarilloUpb, modifier = Modifier.size(16.dp))
                    Text(
                        text = String.format(Locale.US, " %.1f", producto.calificacion),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (producto.descuentoPorcentaje > 0) {
                        Text(
                            text = String.format(Locale.US, "   -%.0f%%", producto.descuentoPorcentaje),
                            style = MaterialTheme.typography.bodySmall,
                            color = VerdeDescuento,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = producto.precioUsd.comoMoneda(Moneda.USD),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                PreciosConvertidos(precioUsd = producto.precioUsd, tasas = tasas)
            }
            // La tarjeta no sabe de Room: recibe si es favorito y avisa cuando se toca el corazon.
            IconButton(onClick = onFavoritoClick, modifier = Modifier.align(Alignment.Top)) {
                Icon(
                    imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                    tint = if (esFavorito) RojoFavorito else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
