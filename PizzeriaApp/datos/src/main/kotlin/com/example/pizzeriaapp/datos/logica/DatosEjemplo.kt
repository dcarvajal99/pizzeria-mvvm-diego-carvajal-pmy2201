package com.example.pizzeriaapp.datos.logica

import com.example.pizzeriaapp.datos.modelo.Bebida
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.Combo
import com.example.pizzeriaapp.datos.modelo.IngredienteAdicional
import com.example.pizzeriaapp.datos.modelo.ItemPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Pizza
import com.example.pizzeriaapp.datos.modelo.PizzaEspecial
import com.example.pizzeriaapp.datos.modelo.Producto
import com.example.pizzeriaapp.datos.modelo.Repartidor
import java.time.LocalDate

// Mismos datos de la semana 3, para mostrar la lógica importada en la pantalla.

fun crearCarta(): List<Producto> {
    val margarita = Pizza("Margarita", 7_990, listOf("Masa", "Salsa", "Queso"))
    val pepperoni = Pizza("Pepperoni", 8_990, listOf("Masa", "Salsa", "Queso", "Pepperoni"))
    val bebida = Bebida("Bebida 1,5 L", 2_490)
    return listOf(
        margarita,
        pepperoni,
        Pizza("Cuatro Quesos", 9_990, listOf("Masa", "Salsa", "Queso", "Queso")),
        PizzaEspecial("Pizza Kotlin", 11_990, listOf("Masa", "Salsa", "Queso", "Pepperoni", "Champiñón")),
        bebida,
        IngredienteAdicional("Queso extra", 1_200, "Queso"),
        Combo("Combo Familiar", 17_990, listOf(margarita, pepperoni, bebida)),
    )
}

fun crearInventario(): Inventario = Inventario(
    mapOf("Masa" to 40, "Salsa" to 40, "Queso" to 60, "Pepperoni" to 20, "Champiñón" to 10, "Bebida 1,5 L" to 24)
)

fun crearRepartidores(): List<Repartidor> = listOf(
    Repartidor("Camila Rojas", "+56 (911) 111-1111", 2),
    Repartidor("Matías Soto", "+56 (922) 222-2222", 8),
    Repartidor("Javiera Muñoz", "+56 (933) 333-3333", 15),
)

/** Pizzería con dos clientes, tres pedidos y la combinación #1 + #2, como en la semana 3. */
fun crearPizzeriaDeEjemplo(): Pizzeria {
    val pizzeria = Pizzeria(crearCarta(), crearInventario(), crearRepartidores())
    val ana = pizzeria.registrarCliente(Cliente("Ana Pérez", "+56 (912) 345-6789", "ana@pizzeria.cl", "Av. Central 100", 9))
    val luis = pizzeria.registrarCliente(Cliente("Luis Soto", "+56 (987) 654-3210", "luis.soto@correo.com", "Los Pinos 200", 3))

    fun producto(nombre: String, categoria: Categoria): Producto =
        pizzeria.buscarProducto(nombre, categoria) ?: error("Falta $nombre en la carta.")
    val enPromocion = LocalDate.of(2026, 11, 15)
    val fueraDePromocion = LocalDate.of(2026, 10, 20)
    pizzeria.registrarPedido(
        Pedido(1, ana, listOf(ItemPedido(producto("Margarita", Categoria.PIZZA), 2)), "Sin cebolla", enPromocion)
    )
    pizzeria.registrarPedido(
        Pedido(
            2, ana,
            listOf(ItemPedido(producto("Pepperoni", Categoria.PIZZA), 2), ItemPedido(producto("Queso extra", Categoria.INGREDIENTE), 1)),
            "Tocar el timbre", enPromocion,
        )
    )
    pizzeria.registrarPedido(
        Pedido(
            3, luis,
            listOf(ItemPedido(producto("Combo Familiar", Categoria.COMBO), 1), ItemPedido(producto("Pizza Kotlin", Categoria.PIZZA), 1)),
            null, fueraDePromocion,
        )
    )
    pizzeria.combinarPedidos(1, 2)
    return pizzeria
}
