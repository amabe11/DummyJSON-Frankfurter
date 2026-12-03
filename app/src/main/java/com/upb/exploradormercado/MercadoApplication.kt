package com.upb.exploradormercado

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.upb.exploradormercado.data.ContenedorDatos

class MercadoApplication : Application(), ImageLoaderFactory {

    /** La capa de datos (data sources + repositorios), creada una sola vez. */
    val contenedor: ContenedorDatos by lazy { ContenedorDatos(this) }

    /** Configura Coil para que las imagenes ya vistas se muestren tambien sin internet. */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false) // reutiliza la imagen guardada aunque este "vencida"
            .build()
}

/** Atajo para los AndroidViewModel: application.contenedor.productoRepository */
val Application.contenedor: ContenedorDatos
    get() = (this as MercadoApplication).contenedor
