package com.example.pizzeriaapp.utilidades

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale
import kotlin.math.roundToInt

private val LOCALE_CHILE: Locale = Locale.forLanguageTag("es-CL")

/** Formato día-mes-año con resolución estricta: rechaza fechas que no existen en el calendario. */
val FORMATO_FECHA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT)

/** Clave de comparación de textos: sin espacios en los extremos y sin distinguir mayúsculas. */
fun claveTexto(texto: String): String = texto.trim().lowercase(Locale.ROOT)

/** 8990 -> "$8.990" (pesos chilenos, sin decimales). */
fun formatearPesos(monto: Int): String = "$%,d".format(LOCALE_CHILE, monto)

fun porcentaje(tasa: Double): String = "${(tasa * 100).roundToInt()}%"

fun formatearFecha(fecha: LocalDate): String = fecha.format(FORMATO_FECHA)
