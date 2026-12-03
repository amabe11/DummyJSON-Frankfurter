package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.FavoritoDao
import com.upb.exploradormercado.model.ProductoResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Hermano de ProductoRepository: este habla con la base de datos, aquel con la API. */
class FavoritosRepository(private val dao: FavoritoDao) {

    fun observarFavoritos(): Flow<List<ProductoResumen>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(producto: ProductoResumen) = dao.insertar(producto.aFavorito())

    suspend fun quitar(id: Int) = dao.eliminarPorId(id)
}
