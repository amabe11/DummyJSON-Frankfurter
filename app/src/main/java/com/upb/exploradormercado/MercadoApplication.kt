package com.upb.exploradormercado

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

/** Configura Coil para que las imagenes ya vistas se muestren tambien sin internet. */
class MercadoApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false) // reutiliza la imagen guardada aunque este "vencida"
            .build()
}
