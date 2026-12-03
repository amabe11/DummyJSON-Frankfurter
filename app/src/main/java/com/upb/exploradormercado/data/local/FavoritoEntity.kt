package com.upb.exploradormercado.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "favoritos": los productos que el usuario marco con el corazon.
 * Guarda una copia del producto para poder mostrar la pantalla de Favoritos sin internet.
 */
@Entity(tableName = "favoritos")
data class FavoritoEntity(
    // El id del producto ya es unico en DummyJSON: se usa como clave primaria.
    @PrimaryKey val id: Int,
    val titulo: String,
    val categoria: String,
    val marca: String?,
    val precioUsd: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String,
    // Momento en que se marco como favorito; sirve para ordenar.
    val agregadoEn: Long = System.currentTimeMillis()
)
