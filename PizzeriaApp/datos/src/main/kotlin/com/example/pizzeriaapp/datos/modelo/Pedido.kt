package com.example.pizzeriaapp.datos.modelo

import com.example.pizzeriaapp.utilidades.RANGO_CANTIDAD
import com.example.pizzeriaapp.utilidades.TASA_PROMOCION_TEMPORADA
import com.example.pizzeriaapp.utilidades.estaEnPromocion
import java.time.LocalDate
import kotlin.math.roundToInt

const val PIZZAS_PARA_DESCUENTO: Int = 3
const val TASA_DESCUENTO: Double = 0.10
const val TASA_IMPUESTO: Double = 0.19 // Supuesto didáctico de la semana 2: el enunciado no indica tasa.

data class ItemPedido(val producto: Producto, val cantidad: Int) {
    init {
        require(cantidad in RANGO_CANTIDAD) { "La cantidad debe estar entre ${RANGO_CANTIDAD.first} y ${RANGO_CANTIDAD.last}." }
    }

    val subtotal: Int get() = producto.precio * cantidad
}

enum class EstadoPedido(val texto: String) {
    RECIBIDO("Recibido"), EN_PREPARACION("En preparación"), LISTO("Listo"),
    EN_CAMINO("En camino"), ENTREGADO("Entregado"), RECHAZADO("Rechazado por falta de ingredientes"),
    COMBINADO("Combinado en otro pedido")
}

data class TotalesPedido(
    val subtotal: Int,
    val descuentoPromocion: Int,
    val descuentoVolumen: Int,
    val descuentoTemporada: Int,
    val impuestos: Int,
    val total: Int,
)

/**
 * Precios netos. Orden: promoción @Promocionable por producto, 10% si el pedido supera 3 pizzas,
 * 5% de temporada si la fecha está en el periodo de promociones e impuesto sobre la base descontada.
 */
fun calcularTotalPedido(items: List<ItemPedido>, fecha: LocalDate): TotalesPedido {
    require(items.isNotEmpty()) { "El pedido debe tener productos." }
    val subtotal = items.sumOf { it.subtotal }
    val descuentoPromocion = items.sumOf { item ->
        item.producto.promocion()?.let { (item.subtotal * it.porcentaje / 100.0).roundToInt() } ?: 0
    }
    val pizzas = items.filter { it.producto.categoria == Categoria.PIZZA }.sumOf { it.cantidad }
    val baseVolumen = subtotal - descuentoPromocion
    val descuentoVolumen = if (pizzas > PIZZAS_PARA_DESCUENTO) (baseVolumen * TASA_DESCUENTO).roundToInt() else 0
    val baseTemporada = baseVolumen - descuentoVolumen
    val descuentoTemporada = if (estaEnPromocion(fecha)) (baseTemporada * TASA_PROMOCION_TEMPORADA).roundToInt() else 0
    val neto = baseTemporada - descuentoTemporada
    val impuestos = (neto * TASA_IMPUESTO).roundToInt()
    return TotalesPedido(subtotal, descuentoPromocion, descuentoVolumen, descuentoTemporada, impuestos, neto + impuestos)
}

/** Admite Pedido + Pedido y la desestructuración val (cliente, productos, total) = pedido. */
class Pedido(
    val id: Int,
    val cliente: Cliente,
    items: List<ItemPedido>,
    val notas: String? = null,
    val fecha: LocalDate = LocalDate.now(),
) {
    val items: List<ItemPedido> = items.toList()
    val cantidadProductos: Int get() = items.sumOf { it.cantidad }
    val cantidadPizzas: Int get() = items.filter { it.producto.categoria == Categoria.PIZZA }.sumOf { it.cantidad }
    var estado: EstadoPedido = EstadoPedido.RECIBIDO
        private set
    var repartidor: Repartidor? = null
        internal set

    init {
        require(id > 0) { "El identificador debe ser positivo." }
        require(items.isNotEmpty() && cantidadProductos in RANGO_CANTIDAD) {
            "El pedido debe tener de ${RANGO_CANTIDAD.first} a ${RANGO_CANTIDAD.last} productos."
        }
    }

    fun calcularTotal(): TotalesPedido = calcularTotalPedido(items, fecha)

    /**
     * Combina dos pedidos del mismo cliente que aún no se preparan. Suma las cantidades de un mismo
     * producto (agrupa con equals/hashCode de Producto) y el total se recalcula con sus descuentos.
     */
    operator fun plus(otro: Pedido): Pedido {
        require(id != otro.id) { "No se puede combinar un pedido consigo mismo." }
        require(cliente == otro.cliente) { "Solo se combinan pedidos del mismo cliente." }
        require(estado == EstadoPedido.RECIBIDO && otro.estado == EstadoPedido.RECIBIDO) {
            "Solo se combinan pedidos en estado Recibido (aún sin preparar)."
        }
        val combinados = (items + otro.items)
            .groupBy { it.producto }
            .map { (producto, grupo) -> ItemPedido(producto, grupo.sumOf { it.cantidad }) }
        val notasCombinadas = listOfNotNull(notas, otro.notas, "Incluye el pedido #${otro.id}").joinToString(" | ")
        return Pedido(id, cliente, combinados, notasCombinadas, fecha)
    }

    operator fun component1(): Cliente = cliente
    operator fun component2(): List<ItemPedido> = items
    operator fun component3(): Int = calcularTotal().total

    fun cambiarEstado(nuevo: EstadoPedido) {
        val permitido = when (estado) {
            EstadoPedido.RECIBIDO -> nuevo in setOf(EstadoPedido.EN_PREPARACION, EstadoPedido.RECHAZADO, EstadoPedido.COMBINADO)
            EstadoPedido.EN_PREPARACION -> nuevo == EstadoPedido.LISTO
            EstadoPedido.LISTO -> nuevo == EstadoPedido.EN_CAMINO
            EstadoPedido.EN_CAMINO -> nuevo == EstadoPedido.ENTREGADO
            EstadoPedido.ENTREGADO, EstadoPedido.RECHAZADO, EstadoPedido.COMBINADO -> false
        }
        require(permitido) { "No se puede pasar de ${estado.texto} a ${nuevo.texto}." }
        estado = nuevo
    }
}
