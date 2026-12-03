package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.TipoCambioDao
import com.upb.exploradormercado.data.remote.FrankfurterService
import com.upb.exploradormercado.data.remote.RetrofitClient
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Coordina Frankfurter y la tabla tipos_cambio: las pantallas leen las tasas de Room. */
class TipoCambioRepository(
    private val dao: TipoCambioDao,
    private val api: FrankfurterService = RetrofitClient.cambioApi
) {

    /** Las ultimas tasas guardadas (sirven sin internet). */
    fun observarTasas(): Flow<List<TipoCambio>> =
        dao.observarTasas().map { filas -> filas.mapNotNull { it.aTipoCambio() }.sortedBy { it.moneda.ordinal } }

    /** Pide USD -> EUR y USD -> BOB y las guarda. Devuelve cuantas tasas llegaron. */
    suspend fun actualizarTasas(): Resultado<Int> = llamarApi {
        val tasas = api.obtenerTasas(base = Moneda.USD.codigo, monedas = MONEDAS_DESTINO)
            .mapNotNull { it.aTipoCambio() }
        dao.reemplazarTodas(tasas.map { it.aEntidad() })
        tasas.size
    }

    companion object {
        val MONEDAS_DESTINO = listOf(Moneda.EUR, Moneda.BOB).joinToString(",") { it.codigo }
    }
}
