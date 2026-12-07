package com.example.pizzeriaapp.utilidades

/** Resultado de una operación que puede fallar. La interfaz recibe un mensaje en vez de una excepción. */
sealed class Resultado<out T> {
    data class Exito<out T>(val valor: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

/** Ejecuta [accion] y convierte los errores de validación (require, check, error) en [Resultado.Error]. */
inline fun <T> ejecutarSeguro(accion: () -> T): Resultado<T> =
    try {
        Resultado.Exito(accion())
    } catch (error: IllegalArgumentException) {
        Resultado.Error(error.message ?: "Dato inválido.")
    } catch (error: IllegalStateException) {
        Resultado.Error(error.message ?: "Operación no permitida.")
    }

/** Transforma el valor de un éxito; un error se mantiene igual. */
inline fun <T, R> Resultado<T>.map(transformar: (T) -> R): Resultado<R> = when (this) {
    is Resultado.Exito -> Resultado.Exito(transformar(valor))
    is Resultado.Error -> this
}
