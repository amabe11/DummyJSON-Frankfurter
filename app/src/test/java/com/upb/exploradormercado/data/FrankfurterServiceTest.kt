package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.TipoCambioLocalDataSource
import com.upb.exploradormercado.data.remote.FabricaRetrofit
import com.upb.exploradormercado.data.remote.FrankfurterService
import com.upb.exploradormercado.data.remote.TipoCambioRemoteDataSource
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Prueba Frankfurter sin internet. */
class FrankfurterServiceTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: FrankfurterService
    private val dao = TipoCambioDaoFalso()

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        api = FabricaRetrofit.crear(servidor.url("/v2/").toString()).create(FrankfurterService::class.java)
    }

    @After
    fun cerrar() {
        servidor.shutdown()
    }

    @Test
    fun pide_usd_a_eur_y_bob_y_lee_la_lista() = runBlocking {
        servidor.enqueue(
            MockResponse().addHeader("Content-Type", "application/json").setBody(
                """[{"date":"2026-12-03","base":"USD","quote":"BOB","rate":11.9523},
                    {"date":"2026-12-03","base":"USD","quote":"EUR","rate":0.92013}]"""
            )
        )

        val repositorio = TipoCambioRepository(TipoCambioLocalDataSource(dao), TipoCambioRemoteDataSource(api))
        val resultado = repositorio.actualizarTasas()

        assertEquals("/v2/rates?base=USD&quotes=EUR%2CBOB", servidor.takeRequest().path)
        assertEquals(2, (resultado as Resultado.Exito).datos)
        val tasas = repositorio.observarTasas().first() // se leen de la tabla tipos_cambio
        assertEquals(listOf(Moneda.EUR, Moneda.BOB), tasas.map { it.moneda }) // ordenadas: EUR, BOB
        assertEquals(0.92013, tasas[0].tasa, 0.000001)
        assertEquals("2026-12-03", tasas[1].fecha)
    }

    @Test
    fun ignora_monedas_que_la_app_no_conoce() = runBlocking {
        servidor.enqueue(
            MockResponse().addHeader("Content-Type", "application/json").setBody(
                """[{"date":"2026-12-03","base":"USD","quote":"JPY","rate":150.1},
                    {"date":"2026-12-03","base":"USD","quote":"EUR","rate":0.92}]"""
            )
        )

        val repositorio = TipoCambioRepository(TipoCambioLocalDataSource(dao), TipoCambioRemoteDataSource(api))
        repositorio.actualizarTasas()
        val tasas = repositorio.observarTasas().first()

        assertEquals(1, tasas.size)
        assertEquals(Moneda.EUR, tasas.single().moneda)
    }

    @Test
    fun error_500_se_traduce_a_resultado_error() = runBlocking {
        servidor.enqueue(MockResponse().setResponseCode(500))

        val resultado = TipoCambioRepository(TipoCambioLocalDataSource(dao), TipoCambioRemoteDataSource(api)).actualizarTasas()

        assertTrue((resultado as Resultado.Error).mensaje.contains("500"))
        assertTrue(dao.filas.value.isEmpty()) // un error no guarda nada
    }
}
