package com.upb.exploradormercado.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoritoEntity::class, ProductoCacheEntity::class, TipoCambioEntity::class], // <- 2 tablas nuevas
    version = 2,                                                                              // <- era 1
    exportSchema = true
)
abstract class MercadoDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao
    abstract fun productoCacheDao(): ProductoCacheDao // <- NUEVO
    abstract fun tipoCambioDao(): TipoCambioDao       // <- NUEVO

    companion object {
        const val NOMBRE = "mercado.db"

        @Volatile
        private var instancia: MercadoDatabase? = null

        /**
         * v1 -> v2: crea las tablas de la cache sin tocar "favoritos".
         * El SQL describe las tablas exactamente igual que las entidades
         * (Int/Double/String = INTEGER/REAL/TEXT NOT NULL, String? = TEXT).
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `productos_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`titulo` TEXT NOT NULL, " +
                        "`categoria` TEXT NOT NULL, " +
                        "`marca` TEXT, " +
                        "`precioUsd` REAL NOT NULL, " +
                        "`descuentoPorcentaje` REAL NOT NULL, " +
                        "`calificacion` REAL NOT NULL, " +
                        "`stock` INTEGER NOT NULL, " +
                        "`miniaturaUrl` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tipos_cambio` (" +
                        "`moneda` TEXT NOT NULL, " +
                        "`base` TEXT NOT NULL, " +
                        "`tasa` REAL NOT NULL, " +
                        "`fecha` TEXT NOT NULL, " +
                        "`actualizadoEn` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`moneda`))"
                )
            }
        }

        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): MercadoDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    MercadoDatabase::class.java,
                    NOMBRE
                )
                    .addMigrations(MIGRACION_1_2) // <- NUEVO
                    .build()
                    .also { instancia = it }
            }
    }
}
