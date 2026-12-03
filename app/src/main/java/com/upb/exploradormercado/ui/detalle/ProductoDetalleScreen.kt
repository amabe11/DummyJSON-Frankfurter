package com.upb.exploradormercado.ui.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.model.convertir
import com.upb.exploradormercado.ui.components.Cargando
import com.upb.exploradormercado.ui.components.MensajeDeError
import com.upb.exploradormercado.ui.components.comoCategoria
import com.upb.exploradormercado.util.comoMoneda
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoDetalleScreen(
    onVolver: () -> Unit,
    viewModel: ProductoDetalleViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val detalle = estado.detalle
    val error = estado.error

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detalle?.titulo ?: "Detalle", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // El corazon solo aparece cuando el detalle ya cargo.
                    if (detalle != null) {
                        IconButton(onClick = viewModel::alternarFavorito) {
                            Icon(
                                imageVector = if (estado.esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (estado.esFavorito) "Quitar de favoritos" else "Agregar a favoritos"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when {
            estado.cargando -> Cargando(modifier)
            error != null -> MensajeDeError(error, onReintentar = viewModel::cargar, modifier = modifier.fillMaxSize())
            detalle != null -> DetalleContenido(detalle, estado.tasas, modifier)
        }
    }
}

@Composable
private fun DetalleContenido(detalle: ProductoDetalle, tasas: List<TipoCambio>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LazyRow(
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(detalle.imagenes) { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = detalle.titulo,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(detalle.titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    listOfNotNull(detalle.marca, detalle.categoria.comoCategoria()).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(String.format(Locale.US, "★ %.2f", detalle.calificacion)) })
                    AssistChip(onClick = {}, label = { Text("Stock: ${detalle.stock}") })
                    if (detalle.descuentoPorcentaje > 0) {
                        AssistChip(onClick = {}, label = { Text(String.format(Locale.US, "-%.0f%%", detalle.descuentoPorcentaje)) })
                    }
                }
            }
        }
        item { TarjetaPrecios(detalle.precioUsd, tasas) }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Descripcion", style = MaterialTheme.typography.titleMedium)
                Text(detalle.descripcion, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** El precio en USD (DummyJSON) y su conversion a EUR y BOB (Frankfurter). */
@Composable
private fun TarjetaPrecios(precioUsd: Double, tasas: List<TipoCambio>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Precio", style = MaterialTheme.typography.labelLarge)
            Text(
                precioUsd.comoMoneda(Moneda.USD),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider()
            val convertidos = tasas.convertir(precioUsd)
            if (convertidos.isEmpty()) {
                Text("Tipo de cambio no disponible", style = MaterialTheme.typography.bodySmall)
            } else {
                convertidos.forEach { precio ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(precio.moneda.nombre, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            precio.monto.comoMoneda(precio.moneda),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    "Tipo de cambio del ${tasas.first().fecha} (Frankfurter)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
