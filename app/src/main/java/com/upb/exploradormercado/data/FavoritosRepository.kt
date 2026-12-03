package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.FavoritoLocalDataSource
import com.upb.exploradormercado.model.ProductoResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Favoritos: solo tienen fuente local (son decisiones del usuario, no vienen de ninguna API). */
class FavoritosRepository(private val local: FavoritoLocalDataSource) {

    fun observarFavoritos(): Flow<List<ProductoResumen>> =
        local.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        local.observarIds().map { ids -> ids.toSet() }

    suspend fun agregar(producto: ProductoResumen) = local.guardar(producto.aFavorito())

    suspend fun quitar(id: Int) = local.eliminar(id)
}
