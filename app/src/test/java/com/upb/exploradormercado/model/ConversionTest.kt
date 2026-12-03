package com.upb.exploradormercado.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversionTest {

    private val tasas = listOf(
        TipoCambio(base = Moneda.USD, moneda = Moneda.EUR, tasa = 0.92, fecha = "2026-12-03"),
        TipoCambio(base = Moneda.USD, moneda = Moneda.BOB, tasa = 6.96, fecha = "2026-12-03")
    )

    @Test
    fun convierte_un_precio_en_usd_a_cada_moneda() {
        val convertidos = tasas.convertir(10.0)

        assertEquals(2, convertidos.size)
        assertEquals(9.2, convertidos.first { it.moneda == Moneda.EUR }.monto, 0.0001)
        assertEquals(69.6, convertidos.first { it.moneda == Moneda.BOB }.monto, 0.0001)
    }

    @Test
    fun sin_tasas_no_hay_conversiones() {
        assertTrue(emptyList<TipoCambio>().convertir(10.0).isEmpty())
    }

    @Test
    fun ignora_tasas_cuya_base_no_es_usd() {
        val otras = tasas + TipoCambio(Moneda.EUR, Moneda.BOB, 7.5, "2026-12-03")
        assertEquals(2, otras.convertir(1.0).size)
    }

    @Test
    fun codigo_de_moneda_desconocido_devuelve_null() {
        assertEquals(Moneda.BOB, Moneda.desdeCodigo("BOB"))
        assertEquals(null, Moneda.desdeCodigo("XYZ"))
    }
}
