package com.upb.exploradormercado.ui.cambio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.model.convertir
import com.upb.exploradormercado.ui.components.Cargando
import com.upb.exploradormercado.ui.components.MensajeDeError
import com.upb.exploradormercado.util.comoMoneda
import com.upb.exploradormercado.util.comoTasa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiposCambioScreen(
    onVolver: () -> Unit,
    viewModel: TiposCambioViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val error = estado.error

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tipos de cambio") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::actualizar, enabled = !estado.cargando) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar tipos de cambio")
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
            estado.tasas.isEmpty() && estado.cargando -> Cargando(modifier)
            estado.tasas.isEmpty() && error != null ->
                MensajeDeError(error, onReintentar = viewModel::actualizar, modifier = modifier.fillMaxSize())
            else -> Column(
                modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (error != null) {
                    Text(
                        "$error Se muestran las ultimas tasas guardadas.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                estado.tasas.forEach { TarjetaTasa(it) }
                Conversor(
                    montoTexto = estado.montoTexto,
                    monto = estado.monto,
                    tasas = estado.tasas,
                    onMontoChange = viewModel::cambiarMonto
                )
                Text(
                    "Fuente: Frankfurter (api.frankfurter.dev), tasas de referencia de bancos centrales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** 1 USD = 0.9201 EUR (y la inversa). */
@Composable
private fun TarjetaTasa(tasa: TipoCambio) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${tasa.base.codigo} → ${tasa.moneda.codigo} · ${tasa.moneda.nombre}", style = MaterialTheme.typography.labelLarge)
            Text(
                "1 ${tasa.base.codigo} = ${tasa.tasa.comoTasa()} ${tasa.moneda.codigo}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            if (tasa.tasa > 0) {
                Text(
                    "1 ${tasa.moneda.codigo} = ${(1 / tasa.tasa).comoTasa()} ${tasa.base.codigo}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text("Fecha: ${tasa.fecha}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Conversor: el usuario escribe un monto en USD y ve el equivalente en EUR y BOB. */
@Composable
private fun Conversor(
    montoTexto: String,
    monto: Double?,
    tasas: List<TipoCambio>,
    onMontoChange: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Conversor", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = montoTexto,
                onValueChange = onMontoChange,
                label = { Text("Monto en USD") },
                singleLine = true,
                isError = monto == null,
                supportingText = { if (monto == null) Text("Escribe un numero valido") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider()
            tasas.convertir(monto ?: 0.0).forEach { precio ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(precio.moneda.nombre)
                    Text(precio.monto.comoMoneda(precio.moneda), fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                "${(monto ?: 0.0).comoMoneda(Moneda.USD)} USD",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
