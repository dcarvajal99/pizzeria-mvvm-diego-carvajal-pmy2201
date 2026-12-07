package com.example.pizzeriaapp.datos.repositorio

import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.ItemPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Producto
import com.example.pizzeriaapp.utilidades.RANGO_CANTIDAD
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.ejecutarSeguro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Acceso a los pedidos. */
interface RepositorioPedidos {
    /** Pedidos vigentes en orden de registro; emite de nuevo con cada pedido nuevo. */
    val pedidos: Flow<List<Pedido>>

    /** Registra un pedido de [cantidad] unidades de [producto] para [cliente], con número correlativo. */
    suspend fun registrar(cliente: Cliente, producto: Producto, cantidad: Int): Resultado<Pedido>
}

/** Pedidos guardados en la [FuenteDatosLocal]. [hoy] entrega la fecha del pedido (fija en las pruebas). */
class RepositorioPedidosLocal(
    private val fuente: FuenteDatosLocal,
    private val hoy: () -> LocalDate = { LocalDate.now() },
) : RepositorioPedidos {
    override val pedidos: Flow<List<Pedido>> =
        fuente.datos.filterNotNull().map { it.pedidos }.distinctUntilChanged()

    override suspend fun registrar(cliente: Cliente, producto: Producto, cantidad: Int): Resultado<Pedido> {
        if (cantidad !in RANGO_CANTIDAD) {
            return Resultado.Error("La cantidad debe estar entre ${RANGO_CANTIDAD.first} y ${RANGO_CANTIDAD.last}.")
        }
        return fuente.modificar {
            ejecutarSeguro {
                val pedido = Pedido(siguienteIdPedido(), cliente, listOf(ItemPedido(producto, cantidad)), fecha = hoy())
                registrarPedido(pedido)
                pedido
            }
        }
    }
}
