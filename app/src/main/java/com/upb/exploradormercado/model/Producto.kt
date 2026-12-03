package com.upb.exploradormercado.model

/**
 * Modelo del dominio: un producto tal como lo dibuja la lista.
 * No es el DTO de la API (ver data/remote) ni la fila de Room (ver data/local):
 * si la API o la base de datos cambian, solo se tocan los mapeadores.
 */
data class ProductoResumen(
    val id: Int,
    val titulo: String,
    val categoria: String,
    val marca: String?,
    val precioUsd: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String
)

/** Modelo del dominio para la pantalla de detalle: todo lo del resumen + descripcion e imagenes. */
data class ProductoDetalle(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val marca: String?,
    val precioUsd: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String,
    val imagenes: List<String>
) {
    fun aResumen(): ProductoResumen = ProductoResumen(
        id = id,
        titulo = titulo,
        categoria = categoria,
        marca = marca,
        precioUsd = precioUsd,
        descuentoPorcentaje = descuentoPorcentaje,
        calificacion = calificacion,
        stock = stock,
        miniaturaUrl = miniaturaUrl
    )
}
