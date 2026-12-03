package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.ProductoLocalDataSource
import com.upb.exploradormercado.data.remote.ProductoRemoteDataSource
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Coordina las dos fuentes de datos del catalogo (fuente unica de verdad):
 * la pantalla SIEMPRE lee de la fuente local; la remota solo sirve para llenarla.
 *
 *   ProductoRepository --> ProductoLocalDataSource  --> ProductoCacheDao (Room)
 *                     \--> ProductoRemoteDataSource --> DummyJsonService (Retrofit)
 */
class ProductoRepository(
    private val local: ProductoLocalDataSource,
    private val remoto: ProductoRemoteDataSource = ProductoRemoteDataSource()
) {

    // La lista que ve el usuario: lo que haya guardado localmente, con o sin internet.
    fun observarProductos(): Flow<List<ProductoResumen>> =
        local.observarTodos().map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayProductosGuardados(): Boolean = local.contar() > 0

    // Pide la pagina que sigue a la fuente remota y la GUARDA en la local. No devuelve la lista:
    // Room la emite sola. Devuelve cuantos productos llegaron.
    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val desplazamiento = local.contar() // lo ya guardado = punto de partida
        val nuevos = remoto.obtenerPagina(limite, desplazamiento).map { it.aResumen() }
        local.guardarPagina(nuevos.map { it.aCache() })
        nuevos.size
    }

    // "Actualizar catalogo": descarga la primera pagina y reemplaza la cache.
    // Si la red falla, la excepcion salta ANTES de borrar: lo guardado no se pierde.
    suspend fun actualizarCatalogo(limite: Int): Resultado<Int> = llamarApi {
        val nuevos = remoto.obtenerPagina(limite, 0).map { it.aResumen() }
        local.reemplazarTodo(nuevos.map { it.aCache() })
        nuevos.size
    }

    suspend fun obtenerProducto(id: Int): Resultado<ProductoDetalle> =
        llamarApi { remoto.obtenerProducto(id).aDetalle() }
}
