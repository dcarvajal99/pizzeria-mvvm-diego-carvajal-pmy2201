package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.datos.logica.Inventario
import com.example.pizzeriaapp.datos.logica.crearPizzeriaDeEjemplo
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.Combo
import com.example.pizzeriaapp.datos.modelo.EstadoPedido
import com.example.pizzeriaapp.datos.modelo.IngredienteAdicional
import com.example.pizzeriaapp.datos.modelo.ItemPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Pizza
import com.example.pizzeriaapp.datos.modelo.PizzaEspecial
import com.example.pizzeriaapp.datos.modelo.TotalesPedido
import com.example.pizzeriaapp.datos.modelo.promocion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Lógica de negocio de las semanas 1 a 4: clases del modelo, costos, promociones e inventario. */
class DatosTest {
    private val fueraDePromocion = LocalDate.of(2026, 1, 15)

    private fun cliente(nombre: String = "Ana", correo: String = "ana@example.com") =
        Cliente(nombre, "+56 (912) 345-6789", correo, "Central 100", 9)

    private fun pizza(nombre: String = "Pizza", precio: Int = 1000) = Pizza(nombre, precio, listOf("Masa", "Queso", "Queso"))

    private fun pedido(cantidad: Int = 1, id: Int = 1, comprador: Cliente = cliente()) =
        Pedido(id, comprador, listOf(ItemPedido(pizza(), cantidad)), fecha = fueraDePromocion)

    // ---------- Lógica de las semanas 1 a 4 ----------
    @Test
    fun descuentoPorVolumenSoloAlSuperarTresPizzas() {
        assertEquals(TotalesPedido(3000, 0, 0, 0, 570, 3570), pedido(3).calcularTotal())
        assertEquals(TotalesPedido(4000, 0, 400, 0, 684, 4284), pedido(4).calcularTotal())
    }

    @Test
    fun anotacionPromocionableSeLeeConReflection() {
        assertEquals(15, PizzaEspecial("Especial", 10_000, listOf("Masa")).promocion()?.porcentaje)
        assertEquals(20, Combo("Combo", 10_000, listOf(pizza())).promocion()?.porcentaje)
        assertNull(pizza().promocion())
    }

    @Test
    fun sumaDePedidosAgrupaProductosYRecalculaDescuentos() {
        val combinado = pedido(2, id = 1) + pedido(2, id = 2, comprador = cliente("ANA", "ANA@EXAMPLE.COM"))
        assertEquals(listOf(ItemPedido(pizza(), 4)), combinado.items)
        assertEquals(400, combinado.calcularTotal().descuentoVolumen)
    }

    @Test
    fun igualdadDeProductosYClientes() {
        assertEquals(pizza("Margarita", 1000), pizza("MARGARITA", 2000))
        assertNotEquals(pizza("Pepperoni"), IngredienteAdicional("Pepperoni", 500, "Pepperoni"))
        assertEquals(2, setOf(cliente(), cliente("ANA"), cliente("Luis", "luis@example.com")).size)
    }

    @Test
    fun inventarioDevuelveFaltantesSinDescontar() {
        val inventario = Inventario(mapOf("Masa" to 10, "Queso" to 1))
        val nuevo = pedido()
        val resultado = inventario.prepararPedido(nuevo)
        assertFalse(resultado.aceptado)
        assertEquals(mapOf("Queso" to 1), resultado.faltantes)
        assertEquals(EstadoPedido.RECHAZADO, nuevo.estado)
    }

    @Test
    fun datosDeEjemploConservanLosTotalesDeLaSemana3() {
        val pizzeria = crearPizzeriaDeEjemplo()
        assertEquals(35_774, pizzeria.buscarPedido(1)?.calcularTotal()?.total)
        assertEquals(29_254, pizzeria.buscarPedido(3)?.calcularTotal()?.total)
        assertEquals("Luis Soto", pizzeria.ultimoCliente?.nombre)
    }
}
