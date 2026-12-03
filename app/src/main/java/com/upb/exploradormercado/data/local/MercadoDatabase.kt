package com.upb.exploradormercado.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoritoEntity::class], version = 1, exportSchema = true)
abstract class MercadoDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao

    companion object {
        const val NOMBRE = "mercado.db"

        @Volatile
        private var instancia: MercadoDatabase? = null

        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): MercadoDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    MercadoDatabase::class.java,
                    NOMBRE
                ).build().also { instancia = it }
            }
    }
}
