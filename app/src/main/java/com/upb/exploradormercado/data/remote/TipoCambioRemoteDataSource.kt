package com.upb.exploradormercado.data.remote

import com.upb.exploradormercado.model.Moneda

/** Fuente de datos REMOTA de tipos de cambio: solo habla con Frankfurter. */
class TipoCambioRemoteDataSource(
    private val api: FrankfurterService = RetrofitClient.cambioApi
) {

    /** /rates?base=USD&quotes=EUR,BOB */
    suspend fun obtenerTasas(base: Moneda, destinos: List<Moneda>): List<TasaDto> =
        api.obtenerTasas(base = base.codigo, monedas = destinos.joinToString(",") { it.codigo })
}
