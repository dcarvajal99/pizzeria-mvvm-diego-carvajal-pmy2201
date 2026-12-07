package com.example.pizzeriaapp.ui.comun

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val ETIQUETA_CARGA_INICIAL: String = "carga_inicial"
const val ETIQUETA_AVISO_PROGRESO: String = "aviso_progreso"

/**
 * Pantalla de carga inicial: indicador circular, el mensaje "Cargando datos..." y una barra que
 * avanza con cada etapa del módulo de datos.
 */
@Composable
fun PantallaCarga(progreso: Progreso?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp).testTag(ETIQUETA_CARGA_INICIAL),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(56.dp))
        Text(
            text = progreso?.titulo ?: TITULO_CARGA_INICIAL,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 24.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
        Text(
            text = progreso?.detalle ?: "Preparando la pizzería",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
        BarraAvance(progreso?.fraccion, Modifier.widthIn(max = 280.dp).fillMaxWidth())
    }
}

/**
 * Aviso bajo la barra superior mientras se genera el resumen o se registra un cliente o pedido.
 * La pantalla sigue visible: solo se deshabilitan los botones hasta que termina.
 */
@Composable
fun AvisoProgreso(progreso: Progreso, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier.fillMaxWidth().testTag(ETIQUETA_AVISO_PROGRESO),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Column(modifier = Modifier.padding(start = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                    Text(text = progreso.titulo, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    progreso.detalle?.let { Text(text = it, style = MaterialTheme.typography.bodySmall) }
                }
            }
            BarraAvance(progreso.fraccion, Modifier.fillMaxWidth().padding(top = 8.dp))
        }
    }
}

/** Barra determinada si se conoce el avance (se anima entre etapas); indeterminada si no. */
@Composable
private fun BarraAvance(fraccion: Float?, modifier: Modifier = Modifier) {
    if (fraccion == null) {
        LinearProgressIndicator(modifier = modifier)
    } else {
        val avance by animateFloatAsState(fraccion, tween(DURACION_FADE_IN_MS), label = "avance")
        LinearProgressIndicator(progress = { avance }, modifier = modifier)
    }
}
