package com.upb.exploradormercado.data

import android.content.Context
import com.upb.exploradormercado.data.local.FavoritoLocalDataSource
import com.upb.exploradormercado.data.local.MercadoDatabase
import com.upb.exploradormercado.data.local.ProductoLocalDataSource
import com.upb.exploradormercado.data.local.TipoCambioLocalDataSource
import com.upb.exploradormercado.data.remote.ProductoRemoteDataSource
import com.upb.exploradormercado.data.remote.TipoCambioRemoteDataSource

/**
 * Arma la capa de datos UNA sola vez para toda la app (inyeccion de dependencias manual):
 *
 *   Room (DAO) / Retrofit (Service)  ->  Data Sources  ->  Repositorios  ->  ViewModels
 *
 * Vive en MercadoApplication; los ViewModels solo piden los repositorios.
 */
class ContenedorDatos(context: Context) {

    private val baseDeDatos = MercadoDatabase.obtener(context)

    // ----- Fuentes de datos -----
    private val productoLocal = ProductoLocalDataSource(baseDeDatos.productoCacheDao())
    private val tipoCambioLocal = TipoCambioLocalDataSource(baseDeDatos.tipoCambioDao())
    private val favoritoLocal = FavoritoLocalDataSource(baseDeDatos.favoritoDao())
    private val productoRemoto = ProductoRemoteDataSource()
    private val tipoCambioRemoto = TipoCambioRemoteDataSource()

    // ----- Repositorios -----
    val productoRepository = ProductoRepository(productoLocal, productoRemoto)
    val tipoCambioRepository = TipoCambioRepository(tipoCambioLocal, tipoCambioRemoto)
    val favoritosRepository = FavoritosRepository(favoritoLocal)
}
