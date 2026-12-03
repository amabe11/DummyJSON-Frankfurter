package com.upb.exploradormercado.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "productos_cache": copia local del catalogo ya descargado.
 * Es distinta de "favoritos" a proposito: la cache se puede borrar o reconstruir,
 * los favoritos son decisiones del usuario y nunca se pierden.
 */
@Entity(tableName = "productos_cache")
data class ProductoCacheEntity(
    @PrimaryKey val id: Int,
    val titulo: String,
    val categoria: String,
    val marca: String?,
    val precioUsd: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String
)
