package com.example.pizzeriaapp.utilidades

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class UtilidadesTest {
    @Test
    fun correoSeNormalizaOSeRechaza() {
        assertEquals("ana@example.com", normalizarCorreo(" ANA@EXAMPLE.COM "))
        for (valor in listOf(null, "", "ana@", "ana example.com", "ana@example", "a..b@example.com")) {
            assertNull("Debió rechazar $valor", normalizarCorreo(valor))
        }
    }

    @Test
    fun telefonoQuedaConFormatoUniforme() {
        assertEquals("+56 (912) 345-6789", formatearTelefono("56 912 345 6789"))
        assertEquals("+56 (912) 345-6789", formatearTelefono("(912) 345-6789"))
        assertEquals("+44 (207) 946-0958", formatearTelefono("+44 207-946-0958"))
        for (valor in listOf(null, "", "abc", "812345678", "12345", "56 912 ABC 6789")) {
            assertNull("Debió rechazar $valor", formatearTelefono(valor))
        }
    }

    @Test
    fun aceptaCelularesChilenosComoLosEscribeUnaPersona() {
        for (valor in listOf("+56 9 1234 5678", "912345678", "9 1234 5678", "56912345678", "+56912345678")) {
            assertEquals("Formato de $valor", "+56 9 1234 5678", formatearTelefono(valor))
        }
        assertTrue(REGEX_TELEFONO_FORMATEADO.matches("+56 9 1234 5678"))
        assertTrue(REGEX_TELEFONO_FORMATEADO.matches("+56 (912) 345-6789"))
    }

    @Test
    fun validarDatosClienteIndicaElErrorDeCadaCampo() {
        val errores = validarDatosCliente(" ", "ana@", "123")
        assertTrue(errores.hayErrores)
        assertEquals("Ingresa el nombre.", errores.nombre)
        assertEquals("Usa el formato nombre@dominio.com.", errores.correo)
        assertEquals("Usa un celular como 9 1234 5678.", errores.telefono)
        val correctos = validarDatosCliente("Ana", "ana@pizzeria.cl", "+56 9 1234 5678")
        assertFalse(correctos.hayErrores)
    }

    @Test
    fun fechaYPeriodoDePromocion() {
        assertEquals(LocalDate.of(2026, 11, 15), convertirFecha("15-11-2026"))
        assertNull(convertirFecha("31-02-2026"))
        assertTrue(estaEnPromocion(LocalDate.of(2026, 11, 1)) && estaEnPromocion(LocalDate.of(2026, 12, 31)))
        assertFalse(estaEnPromocion(LocalDate.of(2026, 10, 31)))
    }

    @Test
    fun formatoDePesosYPorcentaje() {
        assertEquals("$35.774", formatearPesos(35_774))
        assertEquals("19%", porcentaje(0.19))
    }

    @Test
    fun ejecutarSeguroConvierteErroresEnMensajes() {
        assertEquals(Resultado.Exito(4), ejecutarSeguro { 2 + 2 })
        assertEquals(Resultado.Error("Dato malo"), ejecutarSeguro { require(false) { "Dato malo" } })
        assertEquals(Resultado.Error("Estado malo"), ejecutarSeguro { error("Estado malo") })
    }

    @Test
    fun mapTransformaSoloLosExitos() {
        assertEquals(Resultado.Exito("4"), Resultado.Exito(4).map { it.toString() })
        val error: Resultado<Int> = Resultado.Error("falló")
        assertEquals(Resultado.Error("falló"), error.map { it * 2 })
    }
}
