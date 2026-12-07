package com.example.pizzeriaapp.ui.principal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.comun.Seccion

const val ETIQUETA_BOTON_MENU: String = "boton_menu"
const val ETIQUETA_OPCION_ACTUALIZAR: String = "menu_actualizar_resumen"

/**
 * Menú desplegable de la barra superior (DropdownMenu). Lleva a las secciones clave (inicio,
 * clientes, productos y pedidos), marca la sección actual y permite volver a generar el resumen.
 */
@Composable
fun MenuPrincipal(
    seccionActual: Seccion,
    ocupado: Boolean,
    alElegirSeccion: (Seccion) -> Unit,
    alActualizarResumen: () -> Unit,
) {
    // rememberSaveable: si se rota la pantalla con el menú abierto, sigue abierto.
    var abierto by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { abierto = true }, modifier = Modifier.testTag(ETIQUETA_BOTON_MENU)) {
            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Text(
                text = "Ir a",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Seccion.entries.forEach { seccion ->
                val esActual = seccion == seccionActual
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(seccion.titulo, fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal)
                            Text(
                                text = seccion.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = seccion.icono,
                            contentDescription = null,
                            tint = if (esActual) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = if (esActual) {
                        { Icon(Icons.Filled.Check, contentDescription = "Sección actual", tint = MaterialTheme.colorScheme.primary) }
                    } else {
                        null
                    },
                    onClick = {
                        abierto = false
                        alElegirSeccion(seccion)
                    },
                    modifier = Modifier
                        .then(if (esActual) Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) else Modifier)
                        .semantics { selected = esActual }
                        .testTag(seccion.etiquetaOpcionMenu),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            DropdownMenuItem(
                text = { Text("Actualizar resumen") },
                leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                enabled = !ocupado,
                onClick = {
                    abierto = false
                    alActualizarResumen()
                },
                modifier = Modifier.testTag(ETIQUETA_OPCION_ACTUALIZAR),
            )
        }
    }
}
