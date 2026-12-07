package com.example.pizzeriaapp.ui.registro

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import com.example.pizzeriaapp.ui.R
import com.example.pizzeriaapp.ui.comun.ListaDeSeccion
import com.example.pizzeriaapp.ui.comun.Seccion
import com.example.pizzeriaapp.ui.comun.TarjetaCliente
import com.example.pizzeriaapp.ui.comun.TarjetaPedido
import com.example.pizzeriaapp.ui.comun.TituloSeccion
import com.example.pizzeriaapp.ui.comun.animacionElemento

/** Vista de clientes: el formulario de registro y el listado, ambos desde el [EstadoRegistro]. */
@Composable
fun PantallaClientes(estado: EstadoRegistro, ocupado: Boolean, acciones: AccionesRegistro) {
    // Tras registrar un cliente se quita el foco: se cierra el teclado y se ve la confirmación.
    val foco = LocalFocusManager.current
    LaunchedEffect(estado.clientesRegistrados) { if (estado.clientesRegistrados > 0) foco.clearFocus() }
    ListaDeSeccion(Seccion.CLIENTES.etiquetaLista) {
        item { FormularioRegistroCliente(estado.formularioCliente, ocupado, acciones) }
        item { TituloSeccion("${stringResource(R.string.titulo_clientes)} (${estado.clientes.size})") }
        // Los más recientes primero, para que un registro nuevo se vea de inmediato.
        items(estado.clientes.asReversed(), key = { "cliente-${it.nombre}-${it.correo}" }) { cliente ->
            TarjetaCliente(cliente, esUltimo = cliente == estado.clientes.lastOrNull(), modifier = animacionElemento())
        }
    }
}

/** Vista de pedidos: el formulario de nuevo pedido y el listado de pedidos realizados. */
@Composable
fun PantallaPedidos(estado: EstadoRegistro, ocupado: Boolean, acciones: AccionesRegistro) {
    ListaDeSeccion(Seccion.PEDIDOS.etiquetaLista) {
        item { FormularioNuevoPedido(estado, ocupado, acciones) }
        item { TituloSeccion("${stringResource(R.string.titulo_pedidos)} (${estado.pedidos.size})") }
        items(estado.pedidos.asReversed(), key = { "pedido-${it.id}" }) { pedido ->
            TarjetaPedido(pedido, animacionElemento())
        }
    }
}
