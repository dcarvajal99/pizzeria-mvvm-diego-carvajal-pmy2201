package com.example.pizzeriaapp.ui.registro

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.R

const val ETIQUETA_CAMPO_NOMBRE: String = "campo_nombre"
const val ETIQUETA_CAMPO_CORREO: String = "campo_correo"
const val ETIQUETA_CAMPO_TELEFONO: String = "campo_telefono"
const val ETIQUETA_CAMPO_DIRECCION: String = "campo_direccion"
const val ETIQUETA_BOTON_CLIENTE: String = "boton_registrar_cliente"
const val ETIQUETA_BOTON_PEDIDO: String = "boton_registrar_pedido"

/**
 * Formulario de registro de clientes. No guarda ni valida nada: muestra lo que trae [formulario]
 * (texto y errores, desde el RegistroViewModel) y avisa cada cambio y el envío.
 */
@Composable
fun FormularioRegistroCliente(formulario: FormularioCliente, ocupado: Boolean, acciones: AccionesRegistro) {
    val enviar = { acciones.registrarCliente() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = stringResource(R.string.titulo_registrar_cliente), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            CampoTexto(
                formulario.nombre, { acciones.cambiarCampo(CampoCliente.NOMBRE, it) }, "Nombre", null, formulario.errores.nombre,
                ETIQUETA_CAMPO_NOMBRE,
            )
            CampoTexto(
                formulario.correo, { acciones.cambiarCampo(CampoCliente.CORREO, it) }, "Correo", "nombre@dominio.com",
                formulario.errores.correo, ETIQUETA_CAMPO_CORREO, KeyboardType.Email,
            )
            CampoTexto(
                formulario.telefono, { acciones.cambiarCampo(CampoCliente.TELEFONO, it) }, "Celular",
                "Ej.: 9 1234 5678 o +56 9 1234 5678", formulario.errores.telefono, ETIQUETA_CAMPO_TELEFONO, KeyboardType.Phone,
            )
            CampoTexto(
                formulario.direccion, { acciones.cambiarCampo(CampoCliente.DIRECCION, it) }, "Dirección (opcional)", null, null,
                ETIQUETA_CAMPO_DIRECCION, accion = ImeAction.Done, alConfirmar = enviar,
            )
            Button(
                onClick = enviar,
                enabled = !ocupado,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag(ETIQUETA_BOTON_CLIENTE),
            ) { Text("Registrar cliente") }
        }
    }
}

/** Campo con ayuda de formato bajo él; si hay un error, lo muestra en su lugar (en rojo). */
@Composable
private fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    ayuda: String?,
    error: String?,
    etiquetaPrueba: String,
    teclado: KeyboardType = KeyboardType.Text,
    accion: ImeAction = ImeAction.Next,
    alConfirmar: () -> Unit = {},
) {
    val textoInferior = error ?: ayuda
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = textoInferior?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = accion),
        keyboardActions = KeyboardActions(onDone = { alConfirmar() }),
        modifier = Modifier.fillMaxWidth().testTag(etiquetaPrueba),
    )
}

/** Formulario de nuevo pedido: cliente, producto y cantidad, tal como los trae [estado]. */
@Composable
fun FormularioNuevoPedido(estado: EstadoRegistro, ocupado: Boolean, acciones: AccionesRegistro) {
    val formulario = estado.formularioPedido
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.titulo_nuevo_pedido), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Cliente", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                estado.clientes.forEachIndexed { indice, opcion ->
                    FilterChip(selected = indice == formulario.indiceCliente, onClick = { acciones.elegirCliente(indice) }, label = { Text(opcion.nombre) })
                }
            }
            Text(text = "Producto", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                estado.carta.forEachIndexed { indice, opcion ->
                    FilterChip(selected = indice == formulario.indiceProducto, onClick = { acciones.elegirProducto(indice) }, label = { Text(opcion.nombre) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Cantidad", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                BotonCantidad("−", habilitado = estado.puedeRestarCantidad) { acciones.cambiarCantidad(-1) }
                Text(text = "${formulario.cantidad}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                BotonCantidad("+", habilitado = estado.puedeSumarCantidad) { acciones.cambiarCantidad(+1) }
            }
            Button(
                onClick = acciones::registrarPedido,
                enabled = estado.puedeRegistrarPedido && !ocupado,
                modifier = Modifier.fillMaxWidth().testTag(ETIQUETA_BOTON_PEDIDO),
            ) { Text("Registrar pedido") }
        }
    }
}

@Composable
private fun BotonCantidad(texto: String, habilitado: Boolean, alPresionar: () -> Unit) {
    OutlinedButton(
        onClick = alPresionar,
        enabled = habilitado,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(48.dp),
    ) { Text(text = texto, style = MaterialTheme.typography.titleLarge) }
}
