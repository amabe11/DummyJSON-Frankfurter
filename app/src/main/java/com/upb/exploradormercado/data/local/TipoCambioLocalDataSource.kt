package com.upb.exploradormercado.data.local

import kotlinx.coroutines.flow.Flow

/** Fuente de datos LOCAL de tipos de cambio: solo habla con la tabla tipos_cambio (Room). */
class TipoCambioLocalDataSource(private val dao: TipoCambioDao) {

    fun observarTasas(): Flow<List<TipoCambioEntity>> = dao.observarTasas()

    /** Guarda las tasas; al ser la moneda la clave, queda una fila por moneda. */
    suspend fun guardarTasas(tasas: List<TipoCambioEntity>) = dao.reemplazarTodas(tasas)
}
