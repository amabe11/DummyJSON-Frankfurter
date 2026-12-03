package com.upb.exploradormercado.ui.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.ProductoRepository
import com.upb.exploradormercado.data.TipoCambioRepository
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalleUiState(
    val detalle: ProductoDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val tasas: List<TipoCambio> = emptyList()
)

class ProductoDetalleViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repositorio = ProductoRepository()
    private val cambioRepositorio = TipoCambioRepository()

    /** El id llega como argumento de navegacion: detalle/{id}. */
    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _uiState = MutableStateFlow(DetalleUiState())
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerProducto(id)) {
                is Resultado.Exito -> _uiState.update { it.copy(detalle = resultado.datos, cargando = false) }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
        viewModelScope.launch {
            val tasas = cambioRepositorio.obtenerTasas()
            if (tasas is Resultado.Exito) _uiState.update { it.copy(tasas = tasas.datos) }
        }
    }

    companion object {
        const val ARG_ID = "id"
    }
}
