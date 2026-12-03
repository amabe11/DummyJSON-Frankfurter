package com.upb.exploradormercado.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla "tipos_cambio": la ultima tasa descargada de Frankfurter, una fila por moneda. */
@Entity(tableName = "tipos_cambio")
data class TipoCambioEntity(
    @PrimaryKey val moneda: String, // "EUR" o "BOB"
    val base: String,               // "USD"
    val tasa: Double,
    val fecha: String,              // fecha de la tasa segun Frankfurter (AAAA-MM-DD)
    val actualizadoEn: Long = System.currentTimeMillis()
)
