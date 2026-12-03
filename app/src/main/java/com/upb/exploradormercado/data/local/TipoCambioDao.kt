package com.upb.exploradormercado.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TipoCambioDao {

    @Query("SELECT * FROM tipos_cambio ORDER BY moneda DESC") // EUR, BOB
    fun observarTasas(): Flow<List<TipoCambioEntity>>

    // La moneda es la clave: REPLACE deja siempre una sola fila por moneda.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun reemplazarTodas(tasas: List<TipoCambioEntity>)
}
