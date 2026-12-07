package com.example.pizzeriaapp.ui.comun

import com.example.pizzeriaapp.datos.fuente.EtapaCarga

/** Título de la carga inicial; también lo muestra la pantalla de carga antes de la primera etapa. */
const val TITULO_CARGA_INICIAL: String = "Cargando datos..."

/**
 * Notificación de progreso que publica un ViewModel. [fraccion] entre 0 y 1 cuando se conoce el
 * avance (barra determinada); null cuando no (indicador indeterminado).
 */
data class Progreso(val titulo: String, val detalle: String? = null, val fraccion: Float? = null)

/** Aviso para la Snackbar. [id] cambia con cada aviso, para mostrarlo aunque el texto se repita. */
data class Mensaje(val texto: String, val esError: Boolean, val id: Long)

/** Crea los avisos de un ViewModel con un id distinto cada vez. */
class GeneradorAvisos {
    private var ultimoId = 0L

    fun exito(texto: String): Mensaje = Mensaje(texto, esError = false, id = ++ultimoId)

    fun error(texto: String): Mensaje = Mensaje(texto, esError = true, id = ++ultimoId)
}

/** Texto de cada etapa de carga, por ejemplo "Paso 2 de 4 · Leyendo la carta". */
fun EtapaCarga.descripcion(): String {
    val accion = when (this) {
        EtapaCarga.CLIENTES -> "Leyendo clientes"
        EtapaCarga.CARTA -> "Leyendo la carta"
        EtapaCarga.PEDIDOS -> "Leyendo pedidos"
        EtapaCarga.RESUMEN -> "Calculando el resumen"
    }
    return "Paso $numero de ${EtapaCarga.entries.size} · $accion"
}
