package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.remote.FrankfurterService
import com.upb.exploradormercado.data.remote.RetrofitClient
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.TipoCambio
import com.upb.exploradormercado.util.Resultado

/** Unica clase que llama a Frankfurter. Pide USD -> EUR y USD -> BOB. */
class TipoCambioRepository(
    private val api: FrankfurterService = RetrofitClient.cambioApi
) {

    suspend fun obtenerTasas(): Resultado<List<TipoCambio>> = llamarApi {
        api.obtenerTasas(base = Moneda.USD.codigo, monedas = MONEDAS_DESTINO)
            .mapNotNull { it.aTipoCambio() }
            .sortedBy { it.moneda.ordinal } // EUR primero, luego BOB
    }

    companion object {
        val MONEDAS_DESTINO = listOf(Moneda.EUR, Moneda.BOB).joinToString(",") { it.codigo }
    }
}
