package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.remote.DummyJsonService
import com.upb.exploradormercado.data.remote.RetrofitClient
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.util.Resultado

/** Unica clase que llama a DummyJSON. Convierte los DTO a modelos y los errores a [Resultado]. */
class ProductoRepository(
    private val api: DummyJsonService = RetrofitClient.productosApi
) {

    suspend fun obtenerProductos(limite: Int, desplazamiento: Int): Resultado<List<ProductoResumen>> =
        llamarApi {
            api.obtenerProductos(limite, desplazamiento, DummyJsonService.CAMPOS_LISTA)
                .products
                .map { it.aResumen() }
        }

    suspend fun obtenerProducto(id: Int): Resultado<ProductoDetalle> =
        llamarApi { api.obtenerProducto(id).aDetalle() }
}
