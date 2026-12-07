package com.example.pizzeriaapp.ui

import com.example.pizzeriaapp.datos.fuente.EtapaCarga
import com.example.pizzeriaapp.datos.logica.crearPizzeriaDeEjemplo
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.ItemPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Producto
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.datos.repositorio.NuevoCliente
import com.example.pizzeriaapp.datos.repositorio.RepositorioClientes
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidos
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductos
import com.example.pizzeriaapp.datos.repositorio.RepositorioResumen
import com.example.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import java.time.LocalDate

/*
 * Repositorios falsos: implementan las mismas interfaces que los reales, así cada ViewModel se
 * prueba solo, con datos y respuestas controlados. Es posible porque los ViewModels dependen de
 * interfaces y no de la fuente de datos (principio de inversión de dependencias).
 */

val CARTA_DE_EJEMPLO: List<Producto> = crearPizzeriaDeEjemplo().carta
val ANA: Cliente = Cliente("Ana Pérez", "+56 9 1111 2222", "ana@pizzeria.cl", "Av. Central 100", 9)
val LUIS: Cliente = Cliente("Luis Soto", "+56 9 3333 4444", "luis@correo.com", "Los Pinos 200", 3)

class RepositorioClientesFalso(vararg iniciales: Cliente) : RepositorioClientes {
    val flujo = MutableStateFlow(iniciales.toList())
    override val clientes: Flow<List<Cliente>> = flujo
    val recibidos = mutableListOf<NuevoCliente>()

    /** Si no es null, el registro falla con este mensaje (por ejemplo, un duplicado). */
    var error: String? = null

    override suspend fun registrar(nuevo: NuevoCliente): Resultado<Cliente> {
        recibidos += nuevo
        delay(LATENCIA_FALSA_MS)
        error?.let { return Resultado.Error(it) }
        val cliente = Cliente(nuevo.nombre, "+56 9 1234 5678", nuevo.correo, nuevo.direccion.ifEmpty { "Sin dirección" }, 5)
        flujo.value = flujo.value + cliente
        return Resultado.Exito(cliente)
    }
}

class RepositorioProductosFalso(productos: List<Producto> = CARTA_DE_EJEMPLO) : RepositorioProductos {
    val flujo = MutableStateFlow(productos)
    override val productos: Flow<List<Producto>> = flujo
}

class RepositorioPedidosFalso(vararg iniciales: Pedido) : RepositorioPedidos {
    val flujo = MutableStateFlow(iniciales.toList())
    override val pedidos: Flow<List<Pedido>> = flujo
    var error: String? = null

    override suspend fun registrar(cliente: Cliente, producto: Producto, cantidad: Int): Resultado<Pedido> {
        delay(LATENCIA_FALSA_MS)
        error?.let { return Resultado.Error(it) }
        val pedido = Pedido(flujo.value.size + 1, cliente, listOf(ItemPedido(producto, cantidad)), fecha = LocalDate.of(2026, 1, 15))
        flujo.value = flujo.value + pedido
        return Resultado.Exito(pedido)
    }
}

/** Entrega [resumenFinal] después de recorrer las cuatro etapas, cada una con su espera. */
class RepositorioResumenFalso(private val resumenFinal: ResumenPizzeria = ResumenPizzeria(2, 2, "Luis Soto")) : RepositorioResumen {
    val flujo = MutableStateFlow<ResumenPizzeria?>(null)
    override val resumen: Flow<ResumenPizzeria> = flujo.filterNotNull()
    var actualizaciones = 0

    override fun actualizar(): Flow<EtapaCarga> = flow {
        actualizaciones++
        for (etapa in EtapaCarga.entries) {
            emit(etapa)
            delay(LATENCIA_FALSA_MS)
        }
        flujo.value = resumenFinal
    }
}

const val LATENCIA_FALSA_MS: Long = 400
