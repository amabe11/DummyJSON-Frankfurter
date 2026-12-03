package com.upb.exploradormercado.data

import com.upb.exploradormercado.data.local.FavoritoEntity
import com.upb.exploradormercado.data.local.ProductoCacheEntity
import com.upb.exploradormercado.data.local.TipoCambioEntity
import com.upb.exploradormercado.data.remote.ProductoDto
import com.upb.exploradormercado.data.remote.TasaDto
import com.upb.exploradormercado.model.Moneda
import com.upb.exploradormercado.model.ProductoDetalle
import com.upb.exploradormercado.model.ProductoResumen
import com.upb.exploradormercado.model.TipoCambio

// ---------- API (DTO) -> modelo del dominio ----------

fun ProductoDto.aResumen(): ProductoResumen = ProductoResumen(
    id = id,
    titulo = title,
    categoria = category.orEmpty(),
    marca = brand,
    precioUsd = price,
    descuentoPorcentaje = discountPercentage ?: 0.0,
    calificacion = rating ?: 0.0,
    stock = stock ?: 0,
    miniaturaUrl = thumbnail.orEmpty()
)

fun ProductoDto.aDetalle(): ProductoDetalle = ProductoDetalle(
    id = id,
    titulo = title,
    descripcion = description.orEmpty(),
    categoria = category.orEmpty(),
    marca = brand,
    precioUsd = price,
    descuentoPorcentaje = discountPercentage ?: 0.0,
    calificacion = rating ?: 0.0,
    stock = stock ?: 0,
    miniaturaUrl = thumbnail.orEmpty(),
    imagenes = images.orEmpty().ifEmpty { listOfNotNull(thumbnail) }
)

/** Devuelve null si Frankfurter manda una moneda que la app no conoce. */
fun TasaDto.aTipoCambio(): TipoCambio? {
    val monedaBase = Moneda.desdeCodigo(base) ?: return null
    val monedaDestino = Moneda.desdeCodigo(quote) ?: return null
    return TipoCambio(base = monedaBase, moneda = monedaDestino, tasa = rate, fecha = date)
}

// ---------- Room (entidad) <-> modelo del dominio ----------

fun FavoritoEntity.aResumen(): ProductoResumen = ProductoResumen(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precioUsd = precioUsd,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

fun ProductoResumen.aFavorito(): FavoritoEntity = FavoritoEntity(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precioUsd = precioUsd,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

fun ProductoCacheEntity.aResumen(): ProductoResumen = ProductoResumen(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precioUsd = precioUsd,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

fun ProductoResumen.aCache(): ProductoCacheEntity = ProductoCacheEntity(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precioUsd = precioUsd,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

/** Devuelve null si la fila tiene una moneda desconocida. */
fun TipoCambioEntity.aTipoCambio(): TipoCambio? {
    val monedaBase = Moneda.desdeCodigo(base) ?: return null
    val monedaDestino = Moneda.desdeCodigo(moneda) ?: return null
    return TipoCambio(base = monedaBase, moneda = monedaDestino, tasa = tasa, fecha = fecha)
}

fun TipoCambio.aEntidad(): TipoCambioEntity = TipoCambioEntity(
    moneda = moneda.codigo,
    base = base.codigo,
    tasa = tasa,
    fecha = fecha
)
