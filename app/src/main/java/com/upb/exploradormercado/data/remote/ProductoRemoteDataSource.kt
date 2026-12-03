package com.upb.exploradormercado.data.remote

/**
 * Fuente de datos REMOTA de productos: lo unico que sabe hacer es hablar con DummyJSON.
 * Devuelve DTO (la forma del JSON); convertirlos a modelos es trabajo del repositorio.
 */
class ProductoRemoteDataSource(
    private val api: DummyJsonService = RetrofitClient.productosApi
) {

    /** Una pagina del catalogo: /products?limit=..&skip=..&select=.. */
    suspend fun obtenerPagina(limite: Int, desplazamiento: Int): List<ProductoDto> =
        api.obtenerProductos(limite, desplazamiento, DummyJsonService.CAMPOS_LISTA).products

    /** Un producto completo: /products/{id} */
    suspend fun obtenerProducto(id: Int): ProductoDto = api.obtenerProducto(id)
}
