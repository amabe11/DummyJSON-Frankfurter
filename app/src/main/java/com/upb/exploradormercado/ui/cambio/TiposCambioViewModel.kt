package com.upb.exploradormercado.ui.cambio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.TipoCambioRepository
import com.upb.exploradormercado.data.local.MercadoDatabase
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

class TiposCambioViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = TipoCambioRepository(MercadoDatabase.obtener(application).tipoCambioDao())

    // Estado propio de la pantalla (red y conversor). Las tasas vienen de Room.
    private val _estado = MutableStateFlow(TiposCambioUiState())

    val uiState: StateFlow<TiposCambioUiState> = combine(
        _estado,
        repositorio.observarTasas()
    ) { estado, tasas ->
        estado.copy(tasas = tasas)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TiposCambioUiState()
    )

    init {
        actualizar()
    }

    /** Pide las tasas a Frankfurter y las guarda; si falla, se siguen viendo las guardadas. */
    fun actualizar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.actualizarTasas()) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun cambiarMonto(texto: String) {
        // Solo digitos y un separador decimal.
        if (texto.length <= 12 && texto.all { it.isDigit() || it == '.' || it == ',' }) {
            _estado.update { it.copy(montoTexto = texto) }
        }
    }
}
