package com.example.pizzeriaapp.datos.logica

import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.EstadoPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Producto
import com.example.pizzeriaapp.datos.modelo.Repartidor
import com.example.pizzeriaapp.utilidades.claveTexto

/** Registro de una combinación: los dos pedidos originales y el pedido resultante de primero + segundo. */
data class Combinacion(val primero: Pedido, val segundo: Pedido, val resultado: Pedido)

/**
 * Datos de la sesión. Clientes y carta se guardan en conjuntos (Set): add() usa equals/hashCode,
 * por eso un cliente o producto repetido no se vuelve a agregar.
 */
class Pizzeria(cartaInicial: List<Producto>, val inventario: Inventario, val repartidores: List<Repartidor>) {
    private val registroClientes: MutableSet<Cliente> = linkedSetOf()
    private val registroCarta: MutableSet<Producto> = linkedSetOf()
    private val registroPedidos: MutableList<Pedido> = mutableListOf()
    private val registroCombinaciones: MutableList<Combinacion> = mutableListOf()

    var clientesDuplicadosRechazados: Int = 0
        private set
    var productosDuplicadosRechazados: Int = 0
        private set

    val clientes: List<Cliente> get() = registroClientes.toList()
    val carta: List<Producto> get() = registroCarta.toList()
    val pedidos: List<Pedido> get() = registroPedidos.toList()
    val combinaciones: List<Combinacion> get() = registroCombinaciones.toList()
    val pedidosActivos: List<Pedido> get() = registroPedidos.filter { it.estado != EstadoPedido.COMBINADO }

    /** El Set conserva el orden de inserción: el último elemento es el último cliente registrado. */
    val ultimoCliente: Cliente? get() = registroClientes.lastOrNull()

    init {
        for (producto in cartaInicial) agregarProducto(producto)
    }

    /** Devuelve el cliente guardado: el mismo objeto si es nuevo, o el ya registrado si es un duplicado. */
    fun registrarCliente(cliente: Cliente): Cliente {
        if (registroClientes.add(cliente)) return cliente
        clientesDuplicadosRechazados++
        return registroClientes.first { it == cliente }
    }

    /** Devuelve `false` si ya existe un producto con el mismo nombre y categoría. */
    fun agregarProducto(producto: Producto): Boolean {
        if (!registroCarta.add(producto)) {
            productosDuplicadosRechazados++
            return false
        }
        inventario.registrarIngredientes(producto.ingredientes)
        return true
    }

    fun buscarProducto(nombre: String, categoria: Categoria): Producto? =
        registroCarta.find { claveTexto(it.nombre) == claveTexto(nombre) && it.categoria == categoria }

    fun siguienteIdPedido(): Int = registroPedidos.size + 1

    fun registrarPedido(pedido: Pedido) {
        require(registroPedidos.none { it.id == pedido.id }) { "Ya existe el pedido ${pedido.id}." }
        registroPedidos += pedido
    }

    fun buscarPedido(id: Int): Pedido? = registroPedidos.find { it.id == id }

    /**
     * Usa el operador + de Pedido. El resultado reemplaza al primer pedido (conserva su número)
     * y el segundo queda en estado Combinado como historial, sin cobro.
     */
    fun combinarPedidos(idPrimero: Int, idSegundo: Int): Combinacion {
        val primero = buscarPedido(idPrimero) ?: throw IllegalArgumentException("No existe el pedido $idPrimero.")
        val segundo = buscarPedido(idSegundo) ?: throw IllegalArgumentException("No existe el pedido $idSegundo.")
        val resultado = primero + segundo
        segundo.cambiarEstado(EstadoPedido.COMBINADO)
        registroPedidos[registroPedidos.indexOf(primero)] = resultado
        val combinacion = Combinacion(primero, segundo, resultado)
        registroCombinaciones += combinacion
        return combinacion
    }
}

/** Ordena por cercanía ANTES de find; find por sí solo devuelve el primero, no el más cercano. */
fun asignarRepartidor(pedido: Pedido, repartidores: List<Repartidor>): Repartidor? {
    require(pedido.estado == EstadoPedido.LISTO) { "Solo se despachan pedidos Listos." }
    val elegido = repartidores.sortedBy { it.distanciaA(pedido.cliente) }.find { it.disponible }
    elegido?.asignarPedido(pedido)
    return elegido
}
