package com.upb.exploradormercado.data.remote

/*
 * DTO de Frankfurter v2. La respuesta es una LISTA (no un objeto):
 *
 * GET https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB
 * [
 *   { "date": "2026-12-03", "base": "USD", "quote": "BOB", "rate": 11.9523 },
 *   { "date": "2026-12-03", "base": "USD", "quote": "EUR", "rate": 0.92013 }
 * ]
 */
data class TasaDto(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)
