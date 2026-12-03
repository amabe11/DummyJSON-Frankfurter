package com.upb.exploradormercado.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.data.FavoritosRepository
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
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<ProductoResumen> = emptyList(),
    val tasas: List<TipoCambio> = emptyList(),
    val cargando: Boolean = true
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritosRepositorio =
        FavoritosRepository(MercadoDatabase.obtener(application).favoritoDao())
    private val cambioRepositorio = TipoCambioRepository()

    private val tasas = MutableStateFlow<List<TipoCambio>>(emptyList())

    // La lista sale de Room: funciona sin internet.
    val uiState: StateFlow<FavoritosUiState> = combine(
        favoritosRepositorio.observarFavoritos(),
        tasas
    ) { lista, tasas ->
        FavoritosUiState(favoritos = lista, tasas = tasas, cargando = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritosUiState()
    )

    init {
        // Las tasas solo sirven para mostrar los precios convertidos; si no hay internet, se omiten.
        viewModelScope.launch {
            val resultado = cambioRepositorio.obtenerTasas()
            if (resultado is Resultado.Exito) tasas.value = resultado.datos
        }
    }

    fun quitar(producto: ProductoResumen) {
        viewModelScope.launch { favoritosRepositorio.quitar(producto.id) }
    }
}
