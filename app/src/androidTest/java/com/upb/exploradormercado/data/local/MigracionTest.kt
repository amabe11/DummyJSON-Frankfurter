package com.upb.exploradormercado.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Comprueba que pasar de la version 1 a la 2 crea las tablas nuevas y conserva los favoritos. */
@RunWith(AndroidJUnit4::class)
class MigracionTest {

    private val nombreBd = "migracion-test.db"

    @get:Rule
    val ayudante = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        MercadoDatabase::class.java
    )

    @Test
    fun migrar_de_1_a_2_conserva_los_favoritos() {
        // Version 1: solo existe la tabla favoritos, con un producto guardado.
        ayudante.createDatabase(nombreBd, 1).apply {
            execSQL(
                "INSERT INTO favoritos (id, titulo, categoria, marca, precioUsd, descuentoPorcentaje, " +
                    "calificacion, stock, miniaturaUrl, agregadoEn) " +
                    "VALUES (1, 'Essence Mascara', 'beauty', 'Essence', 9.99, 10.48, 2.56, 99, 'url', 123)"
            )
            close()
        }

        // Migra y valida que el esquema resultante sea identico al de las entidades (schemas/2.json).
        val db = ayudante.runMigrationsAndValidate(nombreBd, 2, true, MercadoDatabase.MIGRACION_1_2)

        db.query("SELECT titulo FROM favoritos WHERE id = 1").use { cursor ->
            cursor.moveToFirst()
            assertEquals("Essence Mascara", cursor.getString(0))
        }
        db.query("SELECT COUNT(*) FROM productos_cache").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
        db.query("SELECT COUNT(*) FROM tipos_cambio").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }
}
