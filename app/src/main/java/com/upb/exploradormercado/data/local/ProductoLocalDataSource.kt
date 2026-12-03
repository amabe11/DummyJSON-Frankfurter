package com.upb.exploradormercado.data.local

import kotlinx.coroutines.flow.Flow

/**
 * Fuente de datos LOCAL del catalogo: solo habla con la tabla productos_cache (Room).
 * Trabaja con entidades; convertirlas a modelos es trabajo del repositorio.
 */
class ProductoLocalDataSource(private val dao: ProductoCacheDao) {

    fun observarTodos(): Flow<List<ProductoCacheEntity>> = dao.observarTodos()

    suspend fun contar(): Int = dao.contar()

    /** Agrega una pagina a la cache (en una transaccion). */
    suspend fun guardarPagina(productos: List<ProductoCacheEntity>) = dao.insertarTodos(productos)

    /** Borra la cache y la vuelve a llenar, todo o nada. */
    suspend fun reemplazarTodo(productos: List<ProductoCacheEntity>) = dao.reemplazarTodos(productos)
}
