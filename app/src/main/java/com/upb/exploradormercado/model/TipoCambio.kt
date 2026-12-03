package com.upb.exploradormercado.model

/** Monedas que usa la app. USD es la moneda base de los precios de DummyJSON. */
enum class Moneda(val codigo: String, val simbolo: String, val nombre: String) {
    USD("USD", "$", "Dolar estadounidense"),
    EUR("EUR", "€", "Euro"),
    BOB("BOB", "Bs", "Boliviano");

    companion object {
        fun desdeCodigo(codigo: String): Moneda? = entries.firstOrNull { it.codigo == codigo }
    }
}

/** Una tasa de Frankfurter: 1 [base] = [tasa] [moneda], vigente en [fecha] (AAAA-MM-DD). */
data class TipoCambio(
    val base: Moneda,
    val moneda: Moneda,
    val tasa: Double,
    val fecha: String
)

/** Un monto ya convertido a otra moneda. */
data class PrecioConvertido(
    val moneda: Moneda,
    val monto: Double
)

/**
 * Convierte un precio en USD a cada moneda de la lista de tasas.
 * Ejemplo: 10 USD con [USD->EUR 0.92, USD->BOB 11.95] -> [9.20 EUR, 119.50 BOB].
 * Solo usa las tasas cuya base es USD.
 */
fun List<TipoCambio>.convertir(montoUsd: Double): List<PrecioConvertido> =
    filter { it.base == Moneda.USD }
        .map { PrecioConvertido(moneda = it.moneda, monto = montoUsd * it.tasa) }
