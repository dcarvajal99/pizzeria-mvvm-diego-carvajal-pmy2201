package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.datos.repositorio.NuevoCliente
import com.example.pizzeriaapp.ui.comun.Progreso
import com.example.pizzeriaapp.ui.registro.CampoCliente
import com.example.pizzeriaapp.ui.registro.FormularioCliente
import com.example.pizzeriaapp.ui.registro.RegistroViewModel
import com.example.pizzeriaapp.ui.registro.TITULO_REGISTRAR_CLIENTE
import com.example.pizzeriaapp.ui.registro.TITULO_REGISTRAR_PEDIDO
import com.example.pizzeriaapp.utilidades.ErroresCliente
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** RegistroViewModel con repositorios falsos: formularios, validación, registros y avisos. */
@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    @get:Rule
    val reglaCoroutines = ReglaCoroutines()

    private val clientes = RepositorioClientesFalso(ANA, LUIS)
    private val pedidos = RepositorioPedidosFalso()
    private fun viewModel() = RegistroViewModel(clientes, RepositorioProductosFalso(), pedidos)
    private val RegistroViewModel.actual get() = estado.value!!

    private fun RegistroViewModel.escribirCliente(nombre: String, correo: String, telefono: String) {
        cambiarCampo(CampoCliente.NOMBRE, nombre)
        cambiarCampo(CampoCliente.CORREO, correo)
        cambiarCampo(CampoCliente.TELEFONO, telefono)
    }

    @Test
    fun publicaLosClientesLaCartaYLosPedidosDeLosRepositorios() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        runCurrent()
        assertEquals(listOf(ANA, LUIS), viewModel.actual.clientes)
        assertEquals(CARTA_DE_EJEMPLO, viewModel.actual.carta)
        assertTrue(viewModel.actual.pedidos.isEmpty())
    }

    @Test
    fun datosInvalidosMuestranElErrorDeCadaCampoSinLlamarAlRepositorio() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.escribirCliente("", "diego@duoc", "812345678")
        viewModel.registrarCliente()
        assertEquals(
            ErroresCliente("Ingresa el nombre.", "Usa el formato nombre@dominio.com.", "Usa un celular como 9 1234 5678."),
            viewModel.actual.formularioCliente.errores,
        )
        assertNull(viewModel.actual.progreso)
        assertTrue(clientes.recibidos.isEmpty())
    }

    @Test
    fun corregirUnCampoBorraSoloSuError() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.escribirCliente("", "diego@duoc", "9 1234 5678")
        viewModel.registrarCliente()
        viewModel.cambiarCampo(CampoCliente.CORREO, "diego@duoc.cl")
        val errores = viewModel.actual.formularioCliente.errores
        assertNull(errores.correo)
        assertEquals("Ingresa el nombre.", errores.nombre)
    }

    @Test
    fun registrarClienteMuestraProgresoLimpiaElFormularioYAvisa() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.escribirCliente("Juan Pérez", "juan@gmail.com", "+56 9 1234 5678")
        viewModel.cambiarCampo(CampoCliente.DIRECCION, "Av. Matta 1234")
        viewModel.registrarCliente()
        assertEquals(Progreso(TITULO_REGISTRAR_CLIENTE), viewModel.actual.progreso)
        advanceUntilIdle()
        assertEquals(listOf(NuevoCliente("Juan Pérez", "juan@gmail.com", "+56 9 1234 5678", "Av. Matta 1234")), clientes.recibidos)
        assertNull(viewModel.actual.progreso)
        assertEquals(FormularioCliente(), viewModel.actual.formularioCliente)
        assertEquals("Cliente Juan Pérez registrado.", viewModel.actual.mensaje?.texto)
        assertFalse(viewModel.actual.mensaje!!.esError)
        assertEquals(1, viewModel.actual.clientesRegistrados)
        assertEquals("Juan Pérez", viewModel.actual.clientes.last().nombre)
    }

    @Test
    fun unErrorDelRepositorioSeAvisaYConservaLoEscrito() = runTest(reglaCoroutines.despachador) {
        clientes.error = "Ana Pérez ya está registrado con ese correo."
        val viewModel = viewModel()
        viewModel.escribirCliente("Ana Pérez", "ana@pizzeria.cl", "9 1234 5678")
        viewModel.registrarCliente()
        advanceUntilIdle()
        assertEquals("Ana Pérez ya está registrado con ese correo.", viewModel.actual.mensaje?.texto)
        assertTrue(viewModel.actual.mensaje!!.esError)
        assertEquals("Ana Pérez", viewModel.actual.formularioCliente.nombre)
        assertEquals(0, viewModel.actual.clientesRegistrados)
    }

    @Test
    fun elPedidoParteConElUltimoClienteYCambiaAlRegistrarOtro() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        runCurrent()
        assertEquals(LUIS, viewModel.actual.clienteElegido)
        viewModel.elegirCliente(0)
        assertEquals(ANA, viewModel.actual.clienteElegido)
        viewModel.escribirCliente("Juan Pérez", "juan@gmail.com", "9 1234 5678")
        viewModel.registrarCliente()
        advanceUntilIdle()
        assertEquals("Juan Pérez", viewModel.actual.clienteElegido?.nombre)
    }

    @Test
    fun laCantidadSeMantieneEntreUnoYCien() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        assertFalse(viewModel.actual.puedeRestarCantidad)
        viewModel.cambiarCantidad(-1)
        assertEquals(1, viewModel.actual.formularioPedido.cantidad)
        viewModel.cambiarCantidad(+150)
        assertEquals(100, viewModel.actual.formularioPedido.cantidad)
        assertFalse(viewModel.actual.puedeSumarCantidad)
    }

    @Test
    fun registrarPedidoUsaLoElegidoMuestraProgresoYAvisa() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        runCurrent()
        viewModel.elegirProducto(1)
        viewModel.cambiarCantidad(+1)
        viewModel.registrarPedido()
        assertEquals(Progreso(TITULO_REGISTRAR_PEDIDO), viewModel.actual.progreso)
        assertFalse(viewModel.actual.puedeRegistrarPedido)
        advanceUntilIdle()
        val pedido = pedidos.flujo.value.single()
        assertEquals(LUIS, pedido.cliente)
        assertEquals(CARTA_DE_EJEMPLO[1], pedido.items.single().producto)
        assertEquals(2, pedido.items.single().cantidad)
        assertEquals("Pedido #1 registrado para Luis Soto.", viewModel.actual.mensaje?.texto)
        assertEquals(1, viewModel.actual.formularioPedido.cantidad)
        assertEquals(listOf(pedido), viewModel.actual.pedidos)
    }

    @Test
    fun mientrasRegistraNoAceptaOtraOperacion() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        runCurrent()
        viewModel.registrarPedido()
        viewModel.registrarPedido()
        viewModel.escribirCliente("Juan Pérez", "juan@gmail.com", "9 1234 5678")
        viewModel.registrarCliente()
        advanceUntilIdle()
        assertEquals(1, pedidos.flujo.value.size)
        assertTrue(clientes.recibidos.isEmpty())
    }
}
