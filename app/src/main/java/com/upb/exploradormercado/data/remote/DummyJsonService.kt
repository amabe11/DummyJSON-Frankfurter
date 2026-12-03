package com.upb.exploradormercado.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints de DummyJSON (baseUrl https://dummyjson.com/). */
interface DummyJsonService {

    /** Lista paginada: /products?limit=20&skip=0&select=... */
    @GET("products")
    suspend fun obtenerProductos(
        @Query("limit") limite: Int,
        @Query("skip") desplazamiento: Int,
        @Query("select") campos: String
    ): ProductosResponse

    /** Detalle: /products/1 */
    @GET("products/{id}")
    suspend fun obtenerProducto(
        @Path("id") id: Int
    ): ProductoDto

    companion object {
        /** La lista solo pide los campos que dibuja: la respuesta pesa mucho menos. */
        const val CAMPOS_LISTA = "id,title,category,price,discountPercentage,rating,stock,brand,thumbnail"
    }
}
