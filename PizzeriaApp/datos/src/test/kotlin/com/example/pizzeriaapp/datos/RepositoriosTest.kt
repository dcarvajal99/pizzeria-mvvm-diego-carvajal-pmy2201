package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.datos.fuente.EtapaCarga
import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.logica.crearPizzeriaDeEjemplo
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.datos.modelo.resumirPizzeria
import com.example.pizzeriaapp.datos.repositorio.NuevoCliente
import com.example.pizzeriaapp.datos.repositorio.RepositorioClientesLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioResumenLocal
import com.example.pizzeriaapp.utilidades.Resultado
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Modelo de la arquitectura MVVM (semana 7): la fuente de datos local y los repositorios.
 * Corren sobre el despachador de runTest: la latencia simulada pasa en tiempo virtual.
 */
// currentTime (tiempo virtual de runTest) es experimental en kotlinx-coroutines-test.
@OptIn(ExperimentalCoroutinesApi::class)
class RepositoriosTest {
    private val fueraDePromocion = LocalDate.of(2026, 1, 15)

    /** Los cuatro repositorios comparten la misma fuente, como en la app. */
    private inner class Modelo(alcance: TestScope, latencia: Duration = Duration.ZERO) {
        val fuente = FuenteDatosLocal(crearPizzeriaDeEjemplo(), StandardTestDispatcher(alcance.testScheduler), latencia)
        val clientes = RepositorioClientesLocal(fuente)
        val productos = RepositorioProductosLocal(fuente)
        val pedidos = RepositorioPedidosLocal(fuente) { fueraDePromocion }
        val resumen = RepositorioResumenLocal(fuente)

        suspend fun cargado() = apply { resumen.actualizar().collect() }
    }

    @Test
    fun antesDeLaPrimeraCargaNoHayDatos() = runTest {
        assertNull(Modelo(this).fuente.datos.value)
    }

    @Test
    fun actualizarResumenInformaCadaEtapaYEsperaLaLatencia() = runTest {
        val modelo = Modelo(this, latencia = 400.milliseconds)
        assertEquals(EtapaCarga.entries.toList(), modelo.resumen.actualizar().toList())
        // Tres lecturas (clientes, carta y pedidos) de 400 ms; calcular el resumen no espera.
        assertEquals(1_200L, currentTime)
        assertEquals(ResumenPizzeria(2, 2, "Luis Soto"), modelo.resumen.resumen.first())
    }

    @Test
    fun etapasDeCargaAvanzanHastaCompletar() {
        assertEquals(listOf(1, 2, 3, 4), EtapaCarga.entries.map { it.numero })
        assertEquals(listOf(0.25f, 0.5f, 0.75f, 1f), EtapaCarga.entries.map { it.fraccion })
    }

    @Test
    fun registrarClienteActualizaLosClientesYElResumen() = runTest {
        val modelo = Modelo(this).cargado()
        val resultado = modelo.clientes.registrar(NuevoCliente("Juan Pérez", "Juan@Gmail.com", "+56 9 1234 5678"))
        val juan = (resultado as Resultado.Exito).valor
        assertEquals("juan@gmail.com", juan.correo)
        assertEquals("+56 9 1234 5678", juan.telefono)
        assertEquals("Dirección no informada", juan.direccion)
        // Los flujos de los demás repositorios ven el cambio: no hay que avisarles.
        assertEquals(juan, modelo.clientes.clientes.first().last())
        assertEquals(ResumenPizzeria(3, 2, "Juan Pérez"), modelo.resumen.resumen.first())
    }

    @Test
    fun registrarClienteRechazaDatosInvalidosYDuplicados() = runTest {
        val modelo = Modelo(this).cargado()
        assertEquals(
            Resultado.Error("Usa el formato nombre@dominio.com."),
            modelo.clientes.registrar(NuevoCliente("Diego", "diego@duoc", "9 1234 5678")),
        )
        assertTrue(modelo.clientes.registrar(NuevoCliente("Diego", "diego@duoc.cl", "123")) is Resultado.Error)
        assertTrue(modelo.clientes.registrar(NuevoCliente(" ", "diego@duoc.cl", "9 1234 5678")) is Resultado.Error)
        assertEquals(
            Resultado.Error("Ana Pérez ya está registrado con ese correo."),
            modelo.clientes.registrar(NuevoCliente("ANA PÉREZ", "ana@pizzeria.cl", "9 0000 0000")),
        )
        assertEquals(ResumenPizzeria(2, 2, "Luis Soto"), modelo.resumen.resumen.first())
    }

    @Test
    fun registrarPedidoSumaUnPedidoConNumeroNuevo() = runTest {
        val modelo = Modelo(this).cargado()
        val ana = modelo.clientes.clientes.first().first()
        val margarita = modelo.productos.productos.first().first { it.nombre == "Margarita" && it.categoria == Categoria.PIZZA }
        val resultado = modelo.pedidos.registrar(ana, margarita, 2)
        val pedido = (resultado as Resultado.Exito).valor
        assertEquals(4, pedido.id)
        assertEquals(fueraDePromocion, pedido.fecha)
        assertEquals(pedido, modelo.pedidos.pedidos.first().last())
        assertEquals(3, modelo.resumen.resumen.first().totalPedidos)
        assertEquals(Resultado.Error("La cantidad debe estar entre 1 y 100."), modelo.pedidos.registrar(ana, margarita, 0))
        assertEquals(3, modelo.pedidos.pedidos.first().size)
    }

    @Test
    fun cadaCambioEsperaLaLatenciaYLeerNo() = runTest {
        val modelo = Modelo(this, latencia = 400.milliseconds).cargado()
        val antes = currentTime
        modelo.clientes.registrar(NuevoCliente("Juan Pérez", "juan@gmail.com", "9 1234 5678"))
        assertEquals(antes + 400, currentTime)
        modelo.resumen.resumen.first()
        assertEquals(antes + 400, currentTime)
    }

    @Test
    fun laCartaTieneLosProductosDeLasCuatroCategorias() = runTest {
        val carta = Modelo(this).cargado().productos.productos.first()
        assertEquals(7, carta.size)
        assertEquals(Categoria.entries.toSet(), carta.map { it.categoria }.toSet())
    }

    @Test
    fun resumenCuentaLosPedidosVigentesYElUltimoCliente() {
        val pizzeria = crearPizzeriaDeEjemplo()
        // Los datos de ejemplo tienen 3 pedidos, pero el #2 se combinó con el #1: quedan 2 vigentes.
        assertEquals(3, pizzeria.pedidos.size)
        assertEquals(ResumenPizzeria(2, 2, "Luis Soto"), resumirPizzeria(pizzeria.clientes, pizzeria.pedidosActivos))
        assertEquals(ResumenPizzeria(0, 0, null), resumirPizzeria(emptyList(), emptyList()))
    }
}
