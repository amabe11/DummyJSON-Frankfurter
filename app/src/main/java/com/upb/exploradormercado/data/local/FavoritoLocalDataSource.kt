package com.upb.exploradormercado.data.local

import kotlinx.coroutines.flow.Flow

/** Fuente de datos LOCAL de favoritos: solo habla con la tabla favoritos (Room). */
class FavoritoLocalDataSource(private val dao: FavoritoDao) {

    fun observarFavoritos(): Flow<List<FavoritoEntity>> = dao.observarFavoritos()

    fun observarIds(): Flow<List<Int>> = dao.observarIdsFavoritos()

    suspend fun guardar(favorito: FavoritoEntity) = dao.insertar(favorito)

    suspend fun eliminar(id: Int) = dao.eliminarPorId(id)
}
