package com.upb.exploradormercado.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoCacheDao {

    // DummyJSON entrega los productos por id ascendente: ordenar por id conserva ese orden.
    @Query("SELECT * FROM productos_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<ProductoCacheEntity>>

    // Cuantos hay guardados: tambien es el "skip" de la siguiente pagina de la API.
    @Query("SELECT COUNT(*) FROM productos_cache")
    suspend fun contar(): Int

    // Una sola llamada = una sola transaccion: la pagina se guarda completa o no se guarda.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(productos: List<ProductoCacheEntity>)

    @Query("DELETE FROM productos_cache")
    suspend fun borrarTodos()

    /** "Actualizar catalogo": borra y vuelve a llenar en una transaccion (todo o nada). */
    @Transaction
    suspend fun reemplazarTodos(productos: List<ProductoCacheEntity>) {
        borrarTodos()
        insertarTodos(productos)
    }
}
