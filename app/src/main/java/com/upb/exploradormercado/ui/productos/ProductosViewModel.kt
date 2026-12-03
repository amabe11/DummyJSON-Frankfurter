package com.upb.exploradormercado.ui.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.ProductoRepository
import com.upb.exploradormercado.data.TipoCambioRepository
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Todo lo que la pantalla de productos necesita, en un solo objeto inmutable. */
data class ProductosUiState(
    val productos: List<ProductoResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val tasas: List<TipoCambio> = emptyList(),
    val errorTasas: String? = null
)

class ProductosViewModel(
    private val repositorio: ProductoRepository = ProductoRepository(),
    private val cambioRepositorio: TipoCambioRepository = TipoCambioRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductosUiState())
    val uiState: StateFlow<ProductosUiState> = _uiState.asStateFlow()

    init {
        cargarMas()
        cargarTasas()
    }

    /** Pide la pagina siguiente a DummyJSON. Tambien sirve como "Reintentar". */
    fun cargarMas() {
        val estadoActual = _uiState.value
        if (estadoActual.cargando || !estadoActual.hayMas) return

        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = repositorio.obtenerProductos(
                limite = TAMANO_PAGINA,
                desplazamiento = estadoActual.productos.size
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(
                        productos = it.productos + resultado.datos,
                        cargando = false,
                        hayMas = resultado.datos.size == TAMANO_PAGINA
                    )
                }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    /** Boton Reintentar del error a pantalla completa: vuelve a pedir lo que haya fallado. */
    fun reintentar() {
        cargarMas()
        if (_uiState.value.tasas.isEmpty()) cargarTasas()
    }

    /** Pide a Frankfurter las tasas USD -> EUR y USD -> BOB. */
    fun cargarTasas() {
        _uiState.update { it.copy(errorTasas = null) }
        viewModelScope.launch {
            when (val resultado = cambioRepositorio.obtenerTasas()) {
                is Resultado.Exito -> _uiState.update { it.copy(tasas = resultado.datos) }
                is Resultado.Error -> _uiState.update { it.copy(errorTasas = resultado.mensaje) }
            }
        }
    }

    private companion object {
        const val TAMANO_PAGINA = 20
    }
}
