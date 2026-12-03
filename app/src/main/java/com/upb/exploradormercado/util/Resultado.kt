package com.upb.exploradormercado.util

/** Lo que devuelve un repositorio: "salio bien" con datos o "salio mal" con un mensaje para el usuario. */
sealed class Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
