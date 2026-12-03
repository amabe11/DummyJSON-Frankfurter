package com.upb.exploradormercado.ui.productos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.ui.components.Cargando
import com.upb.exploradormercado.ui.components.MensajeDeError
import com.upb.exploradormercado.ui.components.ProductoCard
import com.upb.exploradormercado.util.comoTasa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(
    onProductoClick: (Int) -> Unit,
    onVerTiposCambio: () -> Unit,
    onVerFavoritos: () -> Unit,
    viewModel: ProductosViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mercado") },
                actions = {
                    IconButton(onClick = viewModel::actualizarCatalogo, enabled = !estado.cargando) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar catalogo")
                    }
                    IconButton(onClick = onVerTiposCambio) {
                        Icon(Icons.Filled.CurrencyExchange, contentDescription = "Ver tipos de cambio")
                    }
                    IconButton(onClick = onVerFavoritos) {
                        BadgedBox(badge = {
                            if (estado.favoritosIds.isNotEmpty()) Badge { Text("${estado.favoritosIds.size}") }
                        }) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Ver favoritos")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        ProductosContenido(
            estado = estado,
            onProductoClick = onProductoClick,
            onVerTiposCambio = onVerTiposCambio,
            onCargarMas = viewModel::cargarMas,
            onReintentar = viewModel::reintentar,
            onReintentarTasas = viewModel::cargarTasas,
            onFavoritoClick = viewModel::alternarFavorito,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun ProductosContenido(
    estado: ProductosUiState,
    onProductoClick: (Int) -> Unit,
    onVerTiposCambio: () -> Unit,
    onCargarMas: () -> Unit,
    onReintentar: () -> Unit,
    onReintentarTasas: () -> Unit,
    onFavoritoClick: (ProductoResumen) -> Unit,
    modifier: Modifier = Modifier
) {
    val error = estado.error
    when {
        // Tres estados, tres dibujos: cargando, error (sin datos) y lista.
        estado.productos.isEmpty() && estado.cargando -> Cargando(modifier)
        estado.productos.isEmpty() && error != null ->
            MensajeDeError(mensaje = error, onReintentar = onReintentar, modifier = modifier.fillMaxSize())
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BannerTipoCambio(
                    tasas = estado.tasas,
                    error = estado.errorTasas,
                    onClick = onVerTiposCambio,
                    onReintentar = onReintentarTasas
                )
            }
            items(estado.productos, key = { it.id }) { producto ->
                ProductoCard(
                    producto = producto,
                    tasas = estado.tasas,
                    esFavorito = producto.id in estado.favoritosIds,
                    onClick = { onProductoClick(producto.id) },
                    onFavoritoClick = { onFavoritoClick(producto) }
                )
            }
            item {
                PieDeLista(
                    cargando = estado.cargando,
                    error = error,
                    hayMas = estado.hayMas,
                    onCargarMas = onCargarMas
                )
            }
        }
    }
}

/** Resumen de Frankfurter arriba de la lista: 1 USD = x EUR / x BOB. */
@Composable
private fun BannerTipoCambio(
    tasas: List<TipoCambio>,
    error: String?,
    onClick: () -> Unit,
    onReintentar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tipo de cambio (Frankfurter)", style = MaterialTheme.typography.labelLarge)
                when {
                    tasas.isNotEmpty() -> {
                        tasas.forEach { tasa ->
                            Text(
                                text = "1 ${Moneda.USD.codigo} = ${tasa.tasa.comoTasa()} ${tasa.moneda.codigo}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text("Fecha: ${tasas.first().fecha}", style = MaterialTheme.typography.bodySmall)
                    }
                    error != null -> {
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = onReintentar) { Text("Reintentar") }
                    }
                    else -> Text("Cargando tipos de cambio...", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Ver tipos de cambio")
        }
    }
}

/** Al final de la lista: cargando, error con Reintentar, "Cargar mas" o fin del catalogo. */
@Composable
private fun PieDeLista(cargando: Boolean, error: String?, hayMas: Boolean, onCargarMas: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        when {
            cargando -> CircularProgressIndicator()
            error != null -> MensajeDeError(mensaje = error, onReintentar = onCargarMas)
            hayMas -> OutlinedButton(onClick = onCargarMas) { Text("Cargar mas") }
            else -> Text(
                "No hay mas productos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
