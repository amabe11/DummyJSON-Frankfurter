package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.remote.DummyJsonService
import com.upb.exploradormercado.data.remote.FabricaRetrofit
import com.upb.exploradormercado.util.Resultado
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Prueba DummyJSON sin internet: el servidor falso responde lo que le digamos. */
class DummyJsonServiceTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: DummyJsonService

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        api = FabricaRetrofit.crear(servidor.url("/").toString()).create(DummyJsonService::class.java)
    }

    @After
    fun cerrar() {
        servidor.shutdown()
    }

    private fun responder(codigo: Int = 200, cuerpo: String) {
        servidor.enqueue(MockResponse().setResponseCode(codigo).addHeader("Content-Type", "application/json").setBody(cuerpo))
    }

    @Test
    fun lista_arma_la_url_con_limit_skip_y_select() = runBlocking {
        responder(cuerpo = """{"products":[],"total":194,"skip":40,"limit":20}""")

        api.obtenerProductos(20, 40, "id,title")

        val peticion = servidor.takeRequest()
        assertEquals("GET", peticion.method)
        assertEquals("/products?limit=20&skip=40&select=id%2Ctitle", peticion.path)
    }

    @Test
    fun repositorio_convierte_el_json_en_modelos() = runBlocking {
        responder(
            cuerpo = """
            {"products":[
              {"id":1,"title":"Essence Mascara","category":"beauty","price":9.99,"discountPercentage":10.48,
               "rating":2.56,"stock":99,"brand":"Essence","thumbnail":"https://cdn/1.webp"},
              {"id":16,"title":"Apple","category":"groceries","price":1.99,"rating":4.19,"stock":8,
               "thumbnail":"https://cdn/16.webp"}
            ],"total":194,"skip":0,"limit":2}
            """.trimIndent()
        )

        val resultado = ProductoRepository(api).obtenerProductos(limite = 2, desplazamiento = 0)

        assertTrue(resultado is Resultado.Exito)
        val productos = (resultado as Resultado.Exito).datos
        assertEquals(2, productos.size)
        assertEquals("Essence Mascara", productos[0].titulo)
        assertEquals(9.99, productos[0].precioUsd, 0.0001)
        assertEquals("Essence", productos[0].marca)
        // "brand" y "discountPercentage" faltan en el segundo: no debe fallar.
        assertNull(productos[1].marca)
        assertEquals(0.0, productos[1].descuentoPorcentaje, 0.0)
    }

    @Test
    fun detalle_usa_el_id_en_la_ruta_y_lee_las_imagenes() = runBlocking {
        responder(
            cuerpo = """{"id":5,"title":"Red Nail Polish","description":"Rojo","category":"beauty","price":8.99,
                "rating":4.3,"stock":71,"thumbnail":"t.webp","images":["1.webp","2.webp"]}"""
        )

        val resultado = ProductoRepository(api).obtenerProducto(5)

        assertEquals("/products/5", servidor.takeRequest().path)
        val detalle = (resultado as Resultado.Exito).datos
        assertEquals("Rojo", detalle.descripcion)
        assertEquals(listOf("1.webp", "2.webp"), detalle.imagenes)
    }

    @Test
    fun un_404_se_traduce_a_un_error_con_el_codigo() = runBlocking {
        responder(codigo = 404, cuerpo = """{"message":"Product with id '999' not found"}""")

        val resultado = ProductoRepository(api).obtenerProducto(999)

        assertTrue(resultado is Resultado.Error)
        assertTrue((resultado as Resultado.Error).mensaje.contains("404"))
    }

    @Test
    fun servidor_caido_se_traduce_a_error_de_conexion() = runBlocking {
        servidor.shutdown() // nadie responde: IOException

        val resultado = ProductoRepository(api).obtenerProductos(20, 0)

        assertTrue((resultado as Resultado.Error).mensaje.contains("conexion"))
    }

    @Test
    fun json_roto_se_traduce_a_error_inesperado() = runBlocking {
        responder(cuerpo = """{"products":"esto no es una lista"}""")

        val resultado = ProductoRepository(api).obtenerProductos(20, 0)

        assertTrue((resultado as Resultado.Error).mensaje.contains("inesperado"))
    }
}
