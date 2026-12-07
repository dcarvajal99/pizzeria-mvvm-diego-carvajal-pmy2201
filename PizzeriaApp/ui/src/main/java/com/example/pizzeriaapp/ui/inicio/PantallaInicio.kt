package com.example.pizzeriaapp.ui.inicio

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.ui.R
import com.example.pizzeriaapp.ui.comun.DURACION_FADE_IN_MS
import com.example.pizzeriaapp.ui.comun.DURACION_FADE_OUT_MS
import com.example.pizzeriaapp.ui.comun.ListaDeSeccion
import com.example.pizzeriaapp.ui.comun.Seccion
import com.example.pizzeriaapp.ui.comun.TarjetaPedido
import com.example.pizzeriaapp.ui.comun.TituloSeccion
import com.example.pizzeriaapp.ui.comun.animacionElemento

const val ETIQUETA_RESUMEN: String = "resumen"
const val ETIQUETA_BOTON_ACTUALIZAR: String = "boton_actualizar_resumen"

/** Paso 5 de la semana 5: "Hay 3 clientes registrados y 2 pedidos realizados." */
fun mensajeResumen(resumen: ResumenPizzeria): String {
    val clientes = if (resumen.totalClientes == 1) "1 cliente registrado" else "${resumen.totalClientes} clientes registrados"
    val pedidos = if (resumen.totalPedidos == 1) "1 pedido realizado" else "${resumen.totalPedidos} pedidos realizados"
    return "Hay $clientes y $pedidos."
}


/** Desde este ancho, los accesos rápidos se ponen uno al lado del otro. */
private val ANCHO_ACCESOS_EN_FILA = 560.dp



/**
 * Vista del inicio. Solo dibuja el [EstadoInicio] que publica el MainViewModel y avisa las acciones
 * de la persona; no calcula ni guarda nada. [ocupado] deshabilita el botón ⟳ mientras otra pantalla
 * también está trabajando.
 */
@Composable
fun PantallaInicio(estado: EstadoInicio, ocupado: Boolean, acciones: AccionesInicio, alIrA: (Seccion) -> Unit) {
    val resumen = estado.resumen ?: return
    ListaDeSeccion(Seccion.INICIO.etiquetaLista) {
        item {
            Text(
                text = stringResource(R.string.mensaje_bienvenida),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item { TarjetaResumen(resumen, ocupado, acciones::actualizarResumen) }
        item { TituloSeccion("Accesos rápidos") }
        item { AccesosRapidos(alIrA) }
        estado.ultimoPedido?.let { ultimo ->
            item { TituloSeccion("Último pedido") }
            item(key = "ultimo-${ultimo.id}") { TarjetaPedido(ultimo, animacionElemento()) }
        }
    }
}

/** Total de clientes, total de pedidos y último cliente registrado, con botón para regenerarlo. */
@Composable
fun TarjetaResumen(resumen: ResumenPizzeria, ocupado: Boolean, alActualizar: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().testTag(ETIQUETA_RESUMEN),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.titulo_resumen),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = alActualizar, enabled = !ocupado, modifier = Modifier.testTag(ETIQUETA_BOTON_ACTUALIZAR)) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Actualizar resumen")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Indicador(resumen.totalClientes, if (resumen.totalClientes == 1) "Cliente" else "Clientes", Modifier.weight(1f))
                Indicador(resumen.totalPedidos, if (resumen.totalPedidos == 1) "Pedido" else "Pedidos", Modifier.weight(1f))
            }
            Text(text = mensajeResumen(resumen), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "Último cliente registrado: ${resumen.ultimoCliente ?: "ninguno"}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun Indicador(valor: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            // Al cambiar el total, el número anterior se desvanece y aparece el nuevo.
            AnimatedContent(
                targetState = valor,
                transitionSpec = { fadeIn(tween(DURACION_FADE_IN_MS)) togetherWith fadeOut(tween(DURACION_FADE_OUT_MS)) },
                label = "total_$etiqueta",
            ) { numero ->
                Text(text = "$numero", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text(text = etiqueta, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private data class Acceso(val seccion: Seccion, val titulo: String, val descripcion: String)

private val ACCESOS = listOf(
    Acceso(Seccion.CLIENTES, "Registrar cliente", "Agrega un cliente nuevo"),
    Acceso(Seccion.PEDIDOS, "Nuevo pedido", "Elige cliente, producto y cantidad"),
    Acceso(Seccion.PRODUCTOS, "Ver la carta", "Pizzas, bebidas, agregados y combos"),
)

/**
 * Atajos a las secciones. En teléfonos van uno bajo otro (ícono a la izquierda); en pantallas
 * anchas (tablet u horizontal) van en fila, como tarjetas verticales de igual altura.
 */
@Composable
private fun AccesosRapidos(alIrA: (Seccion) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= ANCHO_ACCESOS_EN_FILA) {
            Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ACCESOS.forEach { TarjetaAccesoVertical(it, alIrA, Modifier.weight(1f).fillMaxHeight()) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ACCESOS.forEach { TarjetaAcceso(it, alIrA) }
            }
        }
    }
}

@Composable
private fun IconoAcceso(seccion: Seccion) {
    Box(
        modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(seccion.icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

@Composable
private fun TarjetaAccesoVertical(acceso: Acceso, alIrA: (Seccion) -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = { alIrA(acceso.seccion) }, modifier = modifier.testTag(acceso.seccion.etiquetaAcceso)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconoAcceso(acceso.seccion)
            Text(text = acceso.titulo, style = MaterialTheme.typography.titleMedium)
            Text(text = acceso.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TarjetaAcceso(acceso: Acceso, alIrA: (Seccion) -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = { alIrA(acceso.seccion) }, modifier = modifier.fillMaxWidth().testTag(acceso.seccion.etiquetaAcceso)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoAcceso(acceso.seccion)
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(text = acceso.titulo, style = MaterialTheme.typography.titleMedium)
                Text(text = acceso.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
