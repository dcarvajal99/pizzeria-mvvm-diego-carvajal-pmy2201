package com.example.pizzeriaapp.datos.modelo

import com.example.pizzeriaapp.utilidades.claveTexto
import com.example.pizzeriaapp.utilidades.REGEX_CORREO
import com.example.pizzeriaapp.utilidades.REGEX_TELEFONO_FORMATEADO
import kotlin.math.abs

/** Clase base de las personas de la pizzería (semana 2: herencia y polimorfismo). */
open class Usuario(val nombre: String, val telefono: String) {
    init { require(nombre.isNotBlank()) { "El nombre no puede quedar vacío." } }
    open fun describirRol(): String = "Usuario: $nombre"
}

/**
 * Dos clientes son el mismo si coinciden nombre y correo, sin distinguir mayúsculas.
 * Admite desestructuración: val (nombre, correo, telefono) = cliente.
 */
class Cliente(
    nombre: String,
    telefono: String,
    val correo: String,
    val direccion: String,
    val ubicacionKm: Int,
) : Usuario(nombre, telefono) {
    init {
        require(REGEX_CORREO.matches(correo)) { "El correo debe tener el formato nombre@dominio.com." }
        require(REGEX_TELEFONO_FORMATEADO.matches(telefono)) { "El teléfono debe tener el formato +XX (XXX) XXX-XXXX." }
        require(ubicacionKm in 0..100) { "La ubicación debe estar entre 0 y 100 km." }
    }

    override fun describirRol(): String = "Cliente: $nombre, entrega en $direccion"

    operator fun component1(): String = nombre
    operator fun component2(): String = correo
    operator fun component3(): String = telefono

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Cliente) return false
        return claveTexto(nombre) == claveTexto(other.nombre) && claveTexto(correo) == claveTexto(other.correo)
    }

    // Usa la misma clave que equals: dos clientes iguales siempre tienen el mismo hashCode.
    override fun hashCode(): Int = 31 * claveTexto(nombre).hashCode() + claveTexto(correo).hashCode()

    override fun toString(): String = "$nombre <$correo>"
}

class Repartidor(nombre: String, telefono: String, ubicacionInicialKm: Int) : Usuario(nombre, telefono) {
    var ubicacionKm: Int = ubicacionInicialKm
        private set
    var pedidoAsignado: Pedido? = null
        private set
    val disponible: Boolean get() = pedidoAsignado == null

    init { require(ubicacionInicialKm in 0..100) { "La ubicación debe estar entre 0 y 100 km." } }
    override fun describirRol(): String = "Repartidor: $nombre, km $ubicacionKm, ${if (disponible) "disponible" else "ocupado"}"
    fun distanciaA(cliente: Cliente): Int = abs(ubicacionKm - cliente.ubicacionKm)

    fun asignarPedido(pedido: Pedido) {
        require(disponible) { "$nombre ya tiene un pedido asignado." }
        require(pedido.repartidor == null) { "El pedido ya tiene repartidor." }
        require(pedido.estado == EstadoPedido.LISTO) { "El pedido debe estar Listo antes de despacharlo." }
        pedido.cambiarEstado(EstadoPedido.EN_CAMINO)
        pedido.repartidor = this
        pedidoAsignado = pedido
    }

    fun entregarPedido(): String {
        val pedido = pedidoAsignado ?: throw IllegalArgumentException("$nombre no tiene pedido asignado.")
        pedido.cambiarEstado(EstadoPedido.ENTREGADO)
        ubicacionKm = pedido.cliente.ubicacionKm
        pedidoAsignado = null
        return "$nombre entregó el pedido ${pedido.id} a ${pedido.cliente.nombre}."
    }
}
