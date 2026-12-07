package com.example.pizzeriaapp.ui.comun

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Secciones de la app a las que lleva el menú. Cada una es una pantalla que entra con Fade In y
 * sale con Fade Out. Un enum se puede guardar con rememberSaveable, así la sección actual se
 * conserva al rotar la pantalla.
 */
enum class Seccion(val titulo: String, val descripcion: String, val icono: ImageVector) {
    INICIO("Inicio", "Resumen y accesos rápidos", Icons.Filled.Home),
    CLIENTES("Clientes", "Registrar y ver clientes", Icons.Filled.People),
    PRODUCTOS("Productos", "Carta de la pizzería", Icons.Filled.LocalPizza),
    PEDIDOS("Pedidos", "Nuevo pedido y pedidos realizados", Icons.AutoMirrored.Filled.ReceiptLong),
    ;

    /** Etiquetas para las pruebas de interfaz. */
    val etiqueta: String get() = "seccion_${name.lowercase()}"
    val etiquetaOpcionMenu: String get() = "menu_${name.lowercase()}"
    val etiquetaLista: String get() = "lista_${name.lowercase()}"
    val etiquetaAcceso: String get() = "acceso_${name.lowercase()}"
}
