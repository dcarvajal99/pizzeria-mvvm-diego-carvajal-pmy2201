package com.example.pizzeriaapp.datos.modelo

import com.example.pizzeriaapp.utilidades.claveTexto
import com.example.pizzeriaapp.utilidades.formatearPesos

enum class Categoria(val texto: String) {
    PIZZA("Pizza"), BEBIDA("Bebida"), INGREDIENTE("Ingrediente adicional"), COMBO("Combo")
}

/**
 * Dos productos son el mismo si coinciden nombre (sin distinguir mayúsculas) y categoría; el precio no cuenta.
 * Cada elemento de ingredientes consume una porción del inventario.
 */
open class Producto(val nombre: String, val precio: Int, val categoria: Categoria, ingredientes: List<String>) {
    val ingredientes: List<String> = ingredientes.toList()

    init {
        require(nombre.isNotBlank()) { "El producto debe tener nombre." }
        require(precio in 1..1_000_000) { "El precio debe ser de 1 a 1000000 pesos." }
        require(ingredientes.isNotEmpty() && ingredientes.all { it.isNotBlank() }) { "La receta no puede estar vacía." }
    }

    open fun detallarProducto(): String {
        val receta = ingredientes.groupingBy { it }.eachCount().entries.joinToString { "${it.key} x${it.value}" }
        return "$nombre (${categoria.texto}) | ${formatearPesos(precio)} netos | $receta"
    }

    /** Sobrecarga de ==: Kotlin traduce a == b como a.equals(b). */
    override operator fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Producto) return false
        return claveTexto(nombre) == claveTexto(other.nombre) && categoria == other.categoria
    }

    override fun hashCode(): Int = 31 * claveTexto(nombre).hashCode() + categoria.hashCode()

    override fun toString(): String = "$nombre (${categoria.texto})"
}

open class Pizza(nombre: String, precio: Int, ingredientes: List<String>) :
    Producto(nombre, precio, Categoria.PIZZA, ingredientes)

@Promocionable(porcentaje = 15, motivo = "Pizza de especialidad de la casa")
class PizzaEspecial(nombre: String, precio: Int, ingredientes: List<String>) : Pizza(nombre, precio, ingredientes)

class Bebida(nombre: String, precio: Int) : Producto(nombre, precio, Categoria.BEBIDA, listOf(nombre))

/** Porción extra de un ingrediente del inventario; por ejemplo, Queso extra consume una porción de Queso. */
class IngredienteAdicional(nombre: String, precio: Int, ingrediente: String) :
    Producto(nombre, precio, Categoria.INGREDIENTE, listOf(ingrediente))

@Promocionable(porcentaje = 20, motivo = "Combo familiar: dos pizzas y bebida")
class Combo(nombre: String, precio: Int, contenido: List<Producto>) :
    Producto(nombre, precio, Categoria.COMBO, contenido.flatMap { it.ingredientes }) {
    val contenido: List<Producto> = contenido.toList()
    override fun detallarProducto(): String = "${super.detallarProducto()} | incluye ${contenido.joinToString { it.nombre }}"
}
