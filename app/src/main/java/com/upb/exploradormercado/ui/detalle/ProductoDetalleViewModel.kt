package com.upb.exploradormercado.ui.detalle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.FavoritosRepository
import com.upb.exploradormercado.data.ProductoRepository
import com.upb.exploradormercado.data.TipoCambioRepository
import com.upb.exploradormercado.data.local.MercadoDatabase
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalleUiState(
    val detalle: ProductoDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val tasas: List<TipoCambio> = emptyList(),
    val esFavorito: Boolean = false // <- viene de Room
)

/** El constructor debe ser (Application, SavedStateHandle), en ese orden. */
class ProductoDetalleViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repositorio = ProductoRepository()
    private val cambioRepositorio = TipoCambioRepository()
    private val favoritosRepositorio =
        FavoritosRepository(MercadoDatabase.obtener(application).favoritoDao())

    /** El id llega como argumento de navegacion: detalle/{id}. */
    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _estadoApi = MutableStateFlow(DetalleUiState())

    val uiState: StateFlow<DetalleUiState> = combine(
        _estadoApi,
        favoritosRepositorio.observarIds()
    ) { estadoApi, ids ->
        estadoApi.copy(esFavorito = id in ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetalleUiState()
    )

    init {
        cargar()
    }

    fun cargar() {
        _estadoApi.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerProducto(id)) {
                is Resultado.Exito -> _estadoApi.update { it.copy(detalle = resultado.datos, cargando = false) }
                is Resultado.Error -> _estadoApi.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
        viewModelScope.launch {
            val tasas = cambioRepositorio.obtenerTasas()
            if (tasas is Resultado.Exito) _estadoApi.update { it.copy(tasas = tasas.datos) }
        }
    }

    fun alternarFavorito() {
        val estado = uiState.value
        val detalle = estado.detalle ?: return
        viewModelScope.launch {
            if (estado.esFavorito) favoritosRepositorio.quitar(detalle.id)
            else favoritosRepositorio.agregar(detalle.aResumen())
        }
    }

    companion object {
        const val ARG_ID = "id"
    }
}
