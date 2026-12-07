package com.example.pizzeriaapp.datos.logica

import com.example.pizzeriaapp.datos.modelo.EstadoPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.utilidades.RANGO_CANTIDAD

const val MAX_STOCK: Int = 1_000_000

/** Resultado de preparar un pedido. En Android se muestra en pantalla en lugar de imprimirse en consola. */
data class ResultadoPreparacion(val aceptado: Boolean, val faltantes: Map<String, Int>)

/** Recibe la lista de ingredientes de una receta y la escala a un lote de productos. */
fun calcularIngredientesNecesarios(ingredientes: List<String>, cantidad: Int): Map<String, Int> {
    require(cantidad in RANGO_CANTIDAD) { "Cantidad fuera de rango." }
    return ingredientes.groupingBy { it }.eachCount().mapValues { (_, porciones) -> porciones * cantidad }
}

class Inventario(inicial: Map<String, Int>) {
    private val existencias: MutableMap<String, Int> = inicial.toMutableMap()
    val disponibilidad: Map<String, Int> get() = existencias.toMap()

    init {
        require(inicial.keys.all { it.isNotBlank() }) { "El ingrediente debe tener nombre." }
        require(inicial.values.all { it in 0..MAX_STOCK }) { "El inventario no admite cantidades negativas ni mayores a $MAX_STOCK." }
    }

    /** Agrega con stock 0 los ingredientes que aún no existen, para poder reabastecerlos después. */
    fun registrarIngredientes(ingredientes: Collection<String>) {
        for (ingrediente in ingredientes) existencias.putIfAbsent(ingrediente, 0)
    }

    fun reabastecer(ingrediente: String, cantidad: Int) {
        require(ingrediente.isNotBlank()) { "Indica un ingrediente." }
        require(cantidad in 1..MAX_STOCK) { "Agrega de 1 a $MAX_STOCK porciones." }
        val actual = existencias[ingrediente] ?: 0
        require(actual <= MAX_STOCK - cantidad) { "El stock no puede superar $MAX_STOCK porciones." }
        existencias[ingrediente] = actual + cantidad
    }

    /** Valida TODO el pedido antes de descontar. Si falta algo, no consume ningún ingrediente. */
    fun prepararPedido(pedido: Pedido): ResultadoPreparacion {
        require(pedido.estado == EstadoPedido.RECIBIDO) { "Este pedido ya fue procesado." }
        val necesarios = mutableMapOf<String, Int>()
        for (item in pedido.items) {
            val lote = calcularIngredientesNecesarios(item.producto.ingredientes, item.cantidad)
            for ((ingrediente, cantidad) in lote) {
                necesarios[ingrediente] = (necesarios[ingrediente] ?: 0) + cantidad
            }
        }
        val faltantes = necesarios
            .filter { (ingrediente, cantidad) -> (existencias[ingrediente] ?: 0) < cantidad }
            .mapValues { (ingrediente, cantidad) -> cantidad - (existencias[ingrediente] ?: 0) }

        return when {
            faltantes.isNotEmpty() -> {
                pedido.cambiarEstado(EstadoPedido.RECHAZADO)
                ResultadoPreparacion(aceptado = false, faltantes = faltantes)
            }
            else -> {
                for ((ingrediente, cantidad) in necesarios) {
                    existencias[ingrediente] = (existencias[ingrediente] ?: 0) - cantidad
                }
                pedido.cambiarEstado(EstadoPedido.EN_PREPARACION)
                ResultadoPreparacion(aceptado = true, faltantes = emptyMap())
            }
        }
    }
}
