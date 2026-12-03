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
    val favoritosIds: Set<Int> = emptySet()
)

// Lo unico que el ViewModel maneja por su cuenta: el estado de la conexion con las APIs.
private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true,
    val errorTasas: String? = null
)

class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val baseDeDatos = MercadoDatabase.obtener(application)
    private val repositorio = ProductoRepository(baseDeDatos.productoCacheDao())
    private val cambioRepositorio = TipoCambioRepository(baseDeDatos.tipoCambioDao())
    private val favoritosRepositorio = FavoritosRepository(baseDeDatos.favoritoDao())

    private val _estadoRed = MutableStateFlow(EstadoRed())

    // La pantalla nunca muestra lo que llega de la API: siempre muestra lo que hay en Room.
    val uiState: StateFlow<ProductosUiState> = combine(
        repositorio.observarProductos(),       // 1. la lista guardada en Room
        cambioRepositorio.observarTasas(),     // 2. las tasas guardadas en Room
        _estadoRed,                            // 3. cargando / error / hay mas
        favoritosRepositorio.observarIds()     // 4. los favoritos
    ) { productos, tasas, red, favoritosIds ->
        ProductosUiState(
            productos = productos,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            tasas = tasas,
            // Si hay tasas guardadas, un fallo de red no es un problema para el usuario.
            errorTasas = red.errorTasas.takeIf { tasas.isEmpty() },
            favoritosIds = favoritosIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductosUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayProductosGuardados()) {
                // Ya hay datos: se muestran al instante y NO se llama a la API.
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                // Primera vez (cache vacia): hay que descargar la primera pagina.
                pedirSiguientePagina()
            }
        }
        cargarTasas() // las tasas cambian cada dia: se intentan actualizar siempre
    }

    fun cargarMas() {
        val red = _estadoRed.value
        if (red.cargando || !red.hayMas) return

        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch { pedirSiguientePagina() }
    }

    /** Boton Reintentar del error a pantalla completa: vuelve a pedir lo que haya fallado. */
    fun reintentar() {
        cargarMas()
        if (uiState.value.tasas.isEmpty()) cargarTasas()
    }

    /** Descarga la primera pagina otra vez y reemplaza la cache (si falla, no borra nada). */
    fun actualizarCatalogo() {
        if (_estadoRed.value.cargando) return
        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.actualizarCatalogo(TAMANO_PAGINA)) {
                is Resultado.Exito -> _estadoRed.update {
                    it.copy(cargando = false, hayMas = resultado.datos == TAMANO_PAGINA)
                }
                is Resultado.Error -> _estadoRed.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
        cargarTasas()
    }

    fun cargarTasas() {
        _estadoRed.update { it.copy(errorTasas = null) }
        viewModelScope.launch {
            // El resultado NO trae las tasas: el repositorio las guarda en Room y Room las emite solas.
            val resultado = cambioRepositorio.actualizarTasas()
            if (resultado is Resultado.Error) _estadoRed.update { it.copy(errorTasas = resultado.mensaje) }
        }
    }

    private suspend fun pedirSiguientePagina() {
        // El resultado NO trae la lista: el repositorio la guarda en Room y Room la emite sola.
        when (val resultado = repositorio.cargarSiguientePagina(TAMANO_PAGINA)) {
            is Resultado.Exito -> _estadoRed.update {
                it.copy(cargando = false, error = null, hayMas = resultado.datos == TAMANO_PAGINA)
            }
            is Resultado.Error -> _estadoRed.update { it.copy(cargando = false, error = resultado.mensaje) }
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
