package com.upb.exploradormercado.ui.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.FavoritosRepository
import com.upb.exploradormercado.data.ProductoRepository
import com.upb.exploradormercado.data.TipoCambioRepository
import com.upb.exploradormercado.data.local.MercadoDatabase
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Todo lo que la pantalla de productos necesita, en un solo objeto inmutable. */
data class ProductosUiState(
    val productos: List<ProductoResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val tasas: List<TipoCambio> = emptyList(),
    val errorTasas: String? = null,
    val favoritosIds: Set<Int> = emptySet() // <- viene de Room
)

class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ProductoRepository()
    private val cambioRepositorio = TipoCambioRepository()
    private val favoritosRepositorio =
        FavoritosRepository(MercadoDatabase.obtener(application).favoritoDao())

    // Estado que viene de las APIs (privado: solo este ViewModel lo modifica).
    private val _estadoApi = MutableStateFlow(ProductosUiState())

    // Lo que ve la pantalla = estado de las APIs + ids favoritos que emite Room.
    val uiState: StateFlow<ProductosUiState> = combine(
        _estadoApi,
        favoritosRepositorio.observarIds()
    ) { estadoApi, ids ->
        estadoApi.copy(favoritosIds = ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductosUiState(cargando = true)
    )

    init {
        cargarMas()
        cargarTasas()
    }

    /** Pide la pagina siguiente a DummyJSON. */
    fun cargarMas() {
        val estadoActual = _estadoApi.value
        if (estadoActual.cargando || !estadoActual.hayMas) return

        _estadoApi.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = repositorio.obtenerProductos(
                limite = TAMANO_PAGINA,
                desplazamiento = estadoActual.productos.size
            )
            when (resultado) {
                is Resultado.Exito -> _estadoApi.update {
                    it.copy(
                        productos = it.productos + resultado.datos,
                        cargando = false,
                        hayMas = resultado.datos.size == TAMANO_PAGINA
                    )
                }
                is Resultado.Error -> _estadoApi.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    /** Boton Reintentar del error a pantalla completa: vuelve a pedir lo que haya fallado. */
    fun reintentar() {
        cargarMas()
        if (_estadoApi.value.tasas.isEmpty()) cargarTasas()
    }

    /** Pide a Frankfurter las tasas USD -> EUR y USD -> BOB. */
    fun cargarTasas() {
        _estadoApi.update { it.copy(errorTasas = null) }
        viewModelScope.launch {
            when (val resultado = cambioRepositorio.obtenerTasas()) {
                is Resultado.Exito -> _estadoApi.update { it.copy(tasas = resultado.datos) }
                is Resultado.Error -> _estadoApi.update { it.copy(errorTasas = resultado.mensaje) }
            }
        }
    }

    // Si ya era favorito lo quita; si no, lo guarda. Room avisa y el corazon cambia solo.
    fun alternarFavorito(producto: ProductoResumen) {
        val esFavorito = producto.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(producto.id)
            else favoritosRepositorio.agregar(producto)
        }
    }

    private companion object {
        const val TAMANO_PAGINA = 20
    }
}
