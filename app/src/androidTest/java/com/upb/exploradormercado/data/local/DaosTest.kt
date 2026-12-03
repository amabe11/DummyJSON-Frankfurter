package com.upb.exploradormercado.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba los tres DAO contra una base de datos real en memoria (se borra al terminar). */
@RunWith(AndroidJUnit4::class)
class DaosTest {

    private lateinit var db: MercadoDatabase

    @Before
    fun crear() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            MercadoDatabase::class.java
        ).build()
    }

    @After
    fun cerrar() = db.close()

    private fun favorito(id: Int, agregadoEn: Long) = FavoritoEntity(
        id = id, titulo = "Producto $id", categoria = "beauty", marca = null, precioUsd = 9.99,
        descuentoPorcentaje = 10.0, calificacion = 4.5, stock = 3, miniaturaUrl = "url", agregadoEn = agregadoEn
    )

    private fun cache(id: Int) = ProductoCacheEntity(
        id = id, titulo = "Producto $id", categoria = "beauty", marca = "Marca", precioUsd = id.toDouble(),
        descuentoPorcentaje = 0.0, calificacion = 4.0, stock = 1, miniaturaUrl = "url"
    )

    @Test
    fun favoritos_se_insertan_ordenados_por_fecha_y_se_eliminan() = runBlocking {
        val dao = db.favoritoDao()
        dao.insertar(favorito(1, agregadoEn = 100))
        dao.insertar(favorito(2, agregadoEn = 200))

        assertEquals(listOf(2, 1), dao.observarFavoritos().first().map { it.id }) // el mas nuevo primero
        assertEquals(setOf(1, 2), dao.observarIdsFavoritos().first().toSet())

        dao.eliminarPorId(1)
        assertEquals(listOf(2), dao.observarIdsFavoritos().first())
    }

    @Test
    fun insertar_un_favorito_repetido_lo_reemplaza() = runBlocking {
        val dao = db.favoritoDao()
        dao.insertar(favorito(1, agregadoEn = 100))
        dao.insertar(favorito(1, agregadoEn = 300))

        val todos = dao.observarFavoritos().first()
        assertEquals(1, todos.size)
        assertEquals(300L, todos.single().agregadoEn)
    }

    @Test
    fun cache_cuenta_ordena_por_id_y_se_reemplaza_en_transaccion() = runBlocking {
        val dao = db.productoCacheDao()
        dao.insertarTodos(listOf(cache(3), cache(1), cache(2)))

        assertEquals(3, dao.contar())
        assertEquals(listOf(1, 2, 3), dao.observarTodos().first().map { it.id })

        dao.reemplazarTodos(listOf(cache(10)))
        assertEquals(listOf(10), dao.observarTodos().first().map { it.id })
    }

    @Test
    fun borrar_la_cache_no_toca_los_favoritos() = runBlocking {
        db.favoritoDao().insertar(favorito(1, agregadoEn = 100))
        db.productoCacheDao().insertarTodos(listOf(cache(1)))

        db.productoCacheDao().borrarTodos()

        assertEquals(0, db.productoCacheDao().contar())
        assertEquals(listOf(1), db.favoritoDao().observarIdsFavoritos().first())
    }

    @Test
    fun tipos_de_cambio_quedan_una_fila_por_moneda() = runBlocking {
        val dao = db.tipoCambioDao()
        dao.reemplazarTodas(listOf(TipoCambioEntity("EUR", "USD", 0.90, "2026-12-01"), TipoCambioEntity("BOB", "USD", 6.96, "2026-12-01")))
        dao.reemplazarTodas(listOf(TipoCambioEntity("EUR", "USD", 0.92, "2026-12-03")))

        val tasas = dao.observarTasas().first()
        assertEquals(2, tasas.size)
        assertEquals(listOf("EUR", "BOB"), tasas.map { it.moneda })
        assertTrue(tasas.first { it.moneda == "EUR" }.tasa == 0.92)
    }
}
