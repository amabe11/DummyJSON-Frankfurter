package com.upb.exploradormercado.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoints de Frankfurter (baseUrl https://api.frankfurter.dev/v2/). */
interface FrankfurterService {

    /** Tasas de cambio: /rates?base=USD&quotes=EUR,BOB */
    @GET("rates")
    suspend fun obtenerTasas(
        @Query("base") base: String,
        @Query("quotes") monedas: String
    ): List<TasaDto>
}
