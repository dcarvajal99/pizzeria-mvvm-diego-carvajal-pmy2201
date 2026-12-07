package com.example.pizzeriaapp.ui.consulta

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.ui.comun.ListaDeSeccion
import com.example.pizzeriaapp.ui.comun.Seccion
import com.example.pizzeriaapp.ui.comun.TarjetaProducto
import com.example.pizzeriaapp.ui.comun.TituloSeccion
import com.example.pizzeriaapp.ui.comun.animacionElemento

/** Etiqueta del filtro de una categoría, para las pruebas. null es «Todas». */
fun etiquetaFiltro(categoria: Categoria?): String = "filtro_${categoria?.name?.lowercase() ?: "todas"}"

/** Nombre en plural de cada categoría, como título de su grupo y de su filtro. */
fun Categoria.titulo(): String = when (this) {
    Categoria.PIZZA -> "Pizzas"
    Categoria.BEBIDA -> "Bebidas"
    Categoria.INGREDIENTE -> "Ingredientes adicionales"
    Categoria.COMBO -> "Combos"
}

/** Vista de la carta: filtros por categoría y productos agrupados, tal como los trae [estado]. */
@Composable
fun PantallaProductos(estado: EstadoConsulta, acciones: AccionesConsulta) {
    ListaDeSeccion(Seccion.PRODUCTOS.etiquetaLista) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FiltroCategoria("Todas", estado.filtro == null) { acciones.filtrar(null) }
                estado.categorias.forEach { categoria ->
                    FiltroCategoria(categoria.titulo(), estado.filtro == categoria, etiquetaFiltro(categoria)) { acciones.filtrar(categoria) }
                }
            }
        }
        item {
            Text(
                text = "Mostrando ${estado.totalMostrados} de ${estado.totalCarta} productos. Los marcados con promoción tienen descuento al pedirlos.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        estado.grupos.forEach { grupo ->
            item(key = "categoria-${grupo.categoria}") { TituloSeccion(grupo.categoria.titulo(), animacionElemento()) }
            items(grupo.productos, key = { "producto-${it.nombre}-${it.categoria}" }) { TarjetaProducto(it, animacionElemento()) }
        }
    }
}

@Composable
private fun FiltroCategoria(texto: String, elegido: Boolean, etiqueta: String = etiquetaFiltro(null), alElegir: () -> Unit) {
    FilterChip(selected = elegido, onClick = alElegir, label = { Text(texto) }, modifier = Modifier.testTag(etiqueta))
}
