package com.example.pizzeriaapp.ui.comun

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically

/*
 * Tiempos de todas las animaciones de la app, en un solo lugar para que sean consistentes.
 * Patrón "fade through" de Material: la pantalla que sale se desvanece rápido y la que entra
 * aparece cuando la anterior ya casi no se ve, así los textos de ambas no se mezclan.
 */

/** Fade In de una pantalla o sección. */
const val DURACION_FADE_IN_MS: Int = 380

/** Fade Out: más corto que la entrada, para que la pantalla nueva no tenga que esperar. */
const val DURACION_FADE_OUT_MS: Int = 180

/** La entrada parte cuando la salida ya borró cerca del 90 % de la pantalla anterior. */
const val RETRASO_FADE_IN_MS: Int = 120

/** Tiempo total de un cambio de pantalla: 120 ms de retraso + 380 ms de Fade In = medio segundo. */
const val DURACION_CAMBIO_PANTALLA_MS: Int = RETRASO_FADE_IN_MS + DURACION_FADE_IN_MS

val fadeInPantalla: EnterTransition =
    fadeIn(tween(DURACION_FADE_IN_MS, delayMillis = RETRASO_FADE_IN_MS, easing = LinearOutSlowInEasing))

/** LinearOutSlowIn baja la opacidad rápido al principio: la pantalla anterior se va de inmediato. */
val fadeOutPantalla: ExitTransition =
    fadeOut(tween(DURACION_FADE_OUT_MS, easing = LinearOutSlowInEasing))

/** Avisos de progreso: además del fade, se expanden y contraen para no mover el contenido de golpe. */
val entradaAviso: EnterTransition =
    fadeIn(tween(DURACION_FADE_IN_MS)) + expandVertically(tween(DURACION_FADE_OUT_MS))

val salidaAviso: ExitTransition =
    fadeOut(tween(DURACION_FADE_OUT_MS)) + shrinkVertically(tween(DURACION_FADE_IN_MS))
