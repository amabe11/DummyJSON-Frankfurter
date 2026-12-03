package com.upb.exploradormercado.data

import com.upb.exploradormercado.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * Ejecuta una llamada a la API y traduce las excepciones a un [Resultado] que la pantalla entiende.
 * Solo los repositorios la usan.
 */
suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e // cancelar la corrutina no es un error
    } catch (e: HttpException) {
        Resultado.Error("El servidor respondio con un error (codigo ${e.code()}).")
    } catch (e: IOException) {
        Resultado.Error("No hay conexion a internet. Revisa tu red e intentalo de nuevo.")
    } catch (e: Exception) {
        Resultado.Error("Ocurrio un error inesperado.")
    }
