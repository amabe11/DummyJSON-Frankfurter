package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.ProductoCacheDao
import com.upb.exploradormercado.data.remote.DummyJsonService
import com.upb.exploradormercado.data.remote.RetrofitClient
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Coordina DummyJSON y la cache de Room (fuente unica de verdad):
 * la pantalla SIEMPRE lee de Room; la API solo sirve para llenar Room.
 */
class ProductoRepository(
    private val cacheDao: ProductoCacheDao,
    private val api: DummyJsonService = RetrofitClient.productosApi
) {

    // La lista que ve el usuario: lo que haya guardado en Room, con o sin internet.
    fun observarProductos(): Flow<List<ProductoResumen>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayProductosGuardados(): Boolean = cacheDao.contar() > 0

    // Pide la pagina que sigue a la API y la GUARDA en Room. No devuelve la lista:
    // Room la emite sola. Devuelve cuantos productos llegaron.
    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val desplazamiento = cacheDao.contar() // lo ya guardado = punto de partida
        val nuevos = descargar(limite, desplazamiento)
        cacheDao.insertarTodos(nuevos.map { it.aCache() })
        nuevos.size
    }

    // "Actualizar catalogo": descarga la primera pagina y reemplaza la cache.
    // Si la red falla, la excepcion salta ANTES de borrar: lo guardado no se pierde.
    suspend fun actualizarCatalogo(limite: Int): Resultado<Int> = llamarApi {
        val nuevos = descargar(limite, 0)
        cacheDao.reemplazarTodos(nuevos.map { it.aCache() })
        nuevos.size
    }

    suspend fun obtenerProducto(id: Int): Resultado<ProductoDetalle> =
        llamarApi { api.obtenerProducto(id).aDetalle() }

    private suspend fun descargar(limite: Int, desplazamiento: Int): List<ProductoResumen> =
        api.obtenerProductos(limite, desplazamiento, DummyJsonService.CAMPOS_LISTA)
            .products
            .map { it.aResumen() }
}
