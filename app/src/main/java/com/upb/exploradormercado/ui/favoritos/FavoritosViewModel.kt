package com.upb.exploradormercado.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradormercado.contenedor
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.model.TipoCambio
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

    private val favoritosRepositorio = application.contenedor.favoritosRepository
    private val cambioRepositorio = application.contenedor.tipoCambioRepository

    // Aqui no hay red: los favoritos y las tasas salen de Room. Funciona sin internet.
    val uiState: StateFlow<FavoritosUiState> = combine(
        favoritosRepositorio.observarFavoritos(),
        cambioRepositorio.observarTasas()
    ) { lista, tasas ->
        FavoritosUiState(favoritos = lista, tasas = tasas, cargando = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritosUiState()
    )

    fun quitar(producto: ProductoResumen) {
        viewModelScope.launch { favoritosRepositorio.quitar(producto.id) }
    }
}
