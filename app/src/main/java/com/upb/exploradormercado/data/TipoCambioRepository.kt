package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.TipoCambioLocalDataSource
import com.upb.exploradormercado.data.remote.TipoCambioRemoteDataSource
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Coordina las fuentes de datos de tipos de cambio: las pantallas leen de la local (Room)
 * y la remota (Frankfurter) solo sirve para actualizarla.
 */
class TipoCambioRepository(
    private val local: TipoCambioLocalDataSource,
    private val remoto: TipoCambioRemoteDataSource = TipoCambioRemoteDataSource()
) {

    /** Las ultimas tasas guardadas (sirven sin internet). */
    fun observarTasas(): Flow<List<TipoCambio>> =
        local.observarTasas().map { filas -> filas.mapNotNull { it.aTipoCambio() }.sortedBy { it.moneda.ordinal } }

    /** Pide USD -> EUR y USD -> BOB y las guarda. Devuelve cuantas tasas llegaron. */
    suspend fun actualizarTasas(): Resultado<Int> = llamarApi {
        val tasas = remoto.obtenerTasas(base = Moneda.USD, destinos = MONEDAS_DESTINO)
            .mapNotNull { it.aTipoCambio() }
        local.guardarTasas(tasas.map { it.aEntidad() })
        tasas.size
    }

    companion object {
        val MONEDAS_DESTINO = listOf(Moneda.EUR, Moneda.BOB)
    }
}
