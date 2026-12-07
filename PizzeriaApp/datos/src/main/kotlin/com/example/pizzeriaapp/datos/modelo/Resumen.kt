package com.example.pizzeriaapp.datos.modelo

/** Resumen de la pizzería que muestra el inicio. */
data class ResumenPizzeria(val totalClientes: Int, val totalPedidos: Int, val ultimoCliente: String?)

/**
 * Regla de negocio del resumen: cuenta los pedidos vigentes (un pedido absorbido en una combinación
 * no se cuenta dos veces) y el último cliente es el último registrado.
 */
fun resumirPizzeria(clientes: List<Cliente>, pedidosVigentes: List<Pedido>): ResumenPizzeria =
    ResumenPizzeria(clientes.size, pedidosVigentes.size, clientes.lastOrNull()?.nombre)
