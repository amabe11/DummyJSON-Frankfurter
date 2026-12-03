package com.upb.exploradormercado.ui.cambio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.TipoCambioRepository
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TiposCambioUiState(
    val tasas: List<TipoCambio> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    /** Lo que el usuario escribe en el conversor (en USD). */
    val montoTexto: String = "100"
) {
    /** El monto escrito como numero; null si no es valido. */
    val monto: Double? get() = montoTexto.replace(',', '.').toDoubleOrNull()
}

class TiposCambioViewModel(
    private val repositorio: TipoCambioRepository = TipoCambioRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TiposCambioUiState())
    val uiState: StateFlow<TiposCambioUiState> = _uiState.asStateFlow()

    init {
        actualizar()
    }

    fun actualizar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerTasas()) {
                is Resultado.Exito -> _uiState.update { it.copy(tasas = resultado.datos, cargando = false) }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun cambiarMonto(texto: String) {
        // Solo digitos y un separador decimal.
        if (texto.length <= 12 && texto.all { it.isDigit() || it == '.' || it == ',' }) {
            _uiState.update { it.copy(montoTexto = texto) }
        }
    }
}
