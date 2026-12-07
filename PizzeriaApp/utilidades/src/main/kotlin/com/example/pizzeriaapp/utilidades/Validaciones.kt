package com.example.pizzeriaapp.utilidades

import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Locale

// Validaciones de la semana 3 (Regex y Ranges), sin cambios de comportamiento.

/** Formato estándar nombre@dominio.com: usuario, @, dominio y una extensión de 2 o más letras. */
val REGEX_CORREO: Regex = Regex(
    "[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*(?:\\.[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*)*\\.[A-Za-z]{2,}"
)

/** Al escribir un teléfono solo se admiten dígitos, +, espacios, paréntesis, puntos y guiones. */
val REGEX_CARACTERES_TELEFONO: Regex = Regex("[+0-9\\s().-]+")

/** 12 dígitos: código de país (2) y número (3-3-4). Cada grupo se reutiliza al dar formato. */
val REGEX_DIGITOS_TELEFONO: Regex = Regex("(\\d{2})(\\d{3})(\\d{3})(\\d{4})")

/** Celular chileno: 9 dígitos que comienzan con 9, con o sin el código 56 delante. */
val REGEX_CELULAR_CHILE: Regex = Regex("(?:56)?(9)(\\d{4})(\\d{4})")

/** Estilos aceptados: +XX (XXX) XXX-XXXX (semana 3) o celular chileno +56 9 XXXX XXXX. */
val REGEX_TELEFONO_FORMATEADO: Regex = Regex("\\+\\d{2} \\(\\d{3}\\) \\d{3}-\\d{4}|\\+56 9 \\d{4} \\d{4}")

private val REGEX_NO_DIGITO: Regex = Regex("\\D")
private val REGEX_FECHA: Regex = Regex("\\d{2}-\\d{2}-\\d{4}")

const val CODIGO_PAIS_PREDETERMINADO: String = "56"
const val TASA_PROMOCION_TEMPORADA: Double = 0.05

/** Cantidad permitida de productos por línea y por pedido. */
val RANGO_CANTIDAD: IntRange = 1..100

/** Periodo de promociones, con ambos extremos incluidos. */
val PERIODO_PROMOCION: ClosedRange<LocalDate> = LocalDate.of(2026, 11, 1)..LocalDate.of(2026, 12, 31)

/** Devuelve el correo en minúsculas si cumple el formato; null si no lo cumple. */
fun normalizarCorreo(entrada: String?): String? =
    entrada?.trim()?.lowercase(Locale.ROOT)?.takeIf { REGEX_CORREO.matches(it) }

/**
 * Formatea un teléfono con un estilo uniforme. Un celular chileno (9 1234 5678, con o sin +56) queda como
 * +56 9 1234 5678. El formato de la semana 3 (10 dígitos, o código de país y 10 dígitos) queda como
 * +XX (XXX) XXX-XXXX. Devuelve null si no se puede formatear.
 */
fun formatearTelefono(entrada: String?): String? {
    val texto = entrada?.trim() ?: return null
    if (!REGEX_CARACTERES_TELEFONO.matches(texto)) return null
    val digitos = texto.replace(REGEX_NO_DIGITO, "")
    REGEX_CELULAR_CHILE.matchEntire(digitos)?.let { celular ->
        val (nueve, primeraParte, segundaParte) = celular.destructured
        return "+56 $nueve $primeraParte $segundaParte"
    }
    val completo = if (digitos.length == 10) CODIGO_PAIS_PREDETERMINADO + digitos else digitos
    val partes = REGEX_DIGITOS_TELEFONO.matchEntire(completo) ?: return null
    val (pais, area, central, linea) = partes.destructured
    return "+$pais ($area) $central-$linea"
}

/** Convierte dd-mm-aaaa en fecha; devuelve null ante otro formato o una fecha imposible. */
fun convertirFecha(entrada: String?): LocalDate? {
    val texto = entrada?.trim() ?: return null
    if (!REGEX_FECHA.matches(texto)) return null
    return try {
        LocalDate.parse(texto, FORMATO_FECHA)
    } catch (error: DateTimeParseException) {
        null
    }
}

fun estaEnPromocion(fecha: LocalDate): Boolean = fecha in PERIODO_PROMOCION

fun describirPeriodoPromocion(): String =
    "${formatearFecha(PERIODO_PROMOCION.start)} al ${formatearFecha(PERIODO_PROMOCION.endInclusive)}"

/** Error de cada campo del formulario de cliente; null si el campo es válido. */
data class ErroresCliente(val nombre: String? = null, val correo: String? = null, val telefono: String? = null) {
    val hayErrores: Boolean get() = nombre != null || correo != null || telefono != null
    val primero: String? get() = nombre ?: correo ?: telefono
}

/** Validación compartida: el formulario muestra cada error bajo su campo y el repositorio la vuelve a aplicar. */
fun validarDatosCliente(nombre: String, correo: String, telefono: String): ErroresCliente = ErroresCliente(
    nombre = if (nombre.isBlank()) "Ingresa el nombre." else null,
    correo = if (normalizarCorreo(correo) == null) "Usa el formato nombre@dominio.com." else null,
    telefono = if (formatearTelefono(telefono) == null) "Usa un celular como 9 1234 5678." else null,
)
