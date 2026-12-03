package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.ProductoCacheDao
import com.upb.exploradormercado.data.local.ProductoCacheEntity
import com.upb.exploradormercado.data.local.TipoCambioDao
import com.upb.exploradormercado.data.local.TipoCambioEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** DAO en memoria: permite probar los repositorios sin Android ni SQLite. */
class ProductoCacheDaoFalso : ProductoCacheDao {
    val filas = MutableStateFlow<Map<Int, ProductoCacheEntity>>(emptyMap())

    override fun observarTodos(): Flow<List<ProductoCacheEntity>> =
        filas.map { it.values.sortedBy { fila -> fila.id } }

    override suspend fun contar(): Int = filas.value.size

    override suspend fun insertarTodos(productos: List<ProductoCacheEntity>) {
        filas.value = filas.value + productos.associateBy { it.id }
    }

    override suspend fun borrarTodos() {
        filas.value = emptyMap()
    }

    override suspend fun reemplazarTodos(productos: List<ProductoCacheEntity>) {
        filas.value = productos.associateBy { it.id }
    }
}

class TipoCambioDaoFalso : TipoCambioDao {
    val filas = MutableStateFlow<Map<String, TipoCambioEntity>>(emptyMap())

    override fun observarTasas(): Flow<List<TipoCambioEntity>> = filas.map { it.values.toList() }

    override suspend fun reemplazarTodas(tasas: List<TipoCambioEntity>) {
        filas.value = filas.value + tasas.associateBy { it.moneda }
    }
}
