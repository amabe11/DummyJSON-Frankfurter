package com.upb.exploradormercado.data.remote

/*
 * DTO de DummyJSON: reflejan el JSON tal cual llega. Gson ignora los campos que no se declaran.
 *
 * GET https://dummyjson.com/products?limit=20&skip=0
 * {
 *   "products": [ { "id": 1, "title": "Essence Mascara Lash Princess", "price": 9.99, ... } ],
 *   "total": 194, "skip": 0, "limit": 20
 * }
 */
data class ProductosResponse(
    val products: List<ProductoDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

/**
 * Los nombres son iguales a los del JSON (title, discountPercentage...), por eso no hace falta @SerializedName.
 * Los campos que algunos productos no traen (por ejemplo "brand") son anulables.
 */
data class ProductoDto(
    val id: Int,
    val title: String,
    val description: String?,
    val category: String?,
    val price: Double,
    val discountPercentage: Double?,
    val rating: Double?,
    val stock: Int?,
    val brand: String?,
    val thumbnail: String?,
    val images: List<String>?
)
