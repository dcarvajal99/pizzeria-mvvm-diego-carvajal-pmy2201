package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.datos.modelo.ItemPedido
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.ui.comun.Progreso
import com.example.pizzeriaapp.ui.comun.TITULO_CARGA_INICIAL
import com.example.pizzeriaapp.ui.inicio.MainViewModel
import com.example.pizzeriaapp.ui.inicio.TITULO_GENERAR_RESUMEN
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** MainViewModel con repositorios falsos: lo que publica para la pantalla de inicio. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    @get:Rule
    val reglaCoroutines = ReglaCoroutines()

    private val resumen = RepositorioResumenFalso()
    private val pedidos = RepositorioPedidosFalso()
    private fun viewModel() = MainViewModel(resumen, pedidos)
    private val MainViewModel.actual get() = estado.value!!

    @Test
    fun cargaInicialMuestraCargandoDatosPorEtapasYTerminaConElResumen() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        assertTrue(viewModel.actual.cargando)
        viewModel.cargarDatosIniciales()
        // El progreso aparece en el mismo instante en que se pide, antes de la primera etapa.
        assertEquals(Progreso(TITULO_CARGA_INICIAL), viewModel.actual.progreso)
        runCurrent()
        assertEquals(Progreso(TITULO_CARGA_INICIAL, "Paso 1 de 4 · Leyendo clientes", 0.25f), viewModel.actual.progreso)
        advanceTimeBy(LATENCIA_FALSA_MS)
        runCurrent()
        assertEquals("Paso 2 de 4 · Leyendo la carta", viewModel.actual.progreso?.detalle)
        advanceUntilIdle()
        assertNull(viewModel.actual.progreso)
        assertEquals(ResumenPizzeria(2, 2, "Luis Soto"), viewModel.actual.resumen)
        assertTrue(!viewModel.actual.cargando)
    }

    @Test
    fun laCargaInicialNoSeRepiteAlVolverAPedirla() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.cargarDatosIniciales()
        advanceUntilIdle()
        // Por ejemplo, al rotar la pantalla: el ViewModel ya tiene los datos y no vuelve a cargar.
        viewModel.cargarDatosIniciales()
        assertNull(viewModel.actual.progreso)
        assertEquals(1, resumen.actualizaciones)
    }

    @Test
    fun elResumenSeActualizaSoloCuandoCambiaElRepositorio() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.cargarDatosIniciales()
        advanceUntilIdle()
        // Otro ViewModel registró un cliente: el repositorio emite y el inicio lo refleja sin recargar.
        resumen.flujo.value = ResumenPizzeria(3, 2, "Juan Pérez")
        runCurrent()
        assertEquals(ResumenPizzeria(3, 2, "Juan Pérez"), viewModel.actual.resumen)
        assertEquals(1, resumen.actualizaciones)
    }

    @Test
    fun muestraElUltimoPedidoDelRepositorio() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        runCurrent()
        assertNull(viewModel.actual.ultimoPedido)
        val pedido = Pedido(7, ANA, listOf(ItemPedido(CARTA_DE_EJEMPLO.first(), 2)))
        pedidos.flujo.value = listOf(pedido)
        runCurrent()
        assertEquals(pedido, viewModel.actual.ultimoPedido)
    }

    @Test
    fun actualizarResumenMuestraGenerandoResumenYAvisaAlTerminar() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.cargarDatosIniciales()
        advanceUntilIdle()
        viewModel.actualizarResumen()
        assertEquals(TITULO_GENERAR_RESUMEN, viewModel.actual.progreso?.titulo)
        // Un segundo toque mientras se genera no inicia otra actualización.
        viewModel.actualizarResumen()
        advanceUntilIdle()
        assertNull(viewModel.actual.progreso)
        assertEquals("Resumen actualizado.", viewModel.actual.mensaje?.texto)
        assertEquals(2, resumen.actualizaciones)
    }

    @Test
    fun unMensajeMostradoSeDescartaSinBorrarUnoMasNuevo() = runTest(reglaCoroutines.despachador) {
        val viewModel = viewModel()
        viewModel.cargarDatosIniciales()
        advanceUntilIdle()
        viewModel.actualizarResumen()
        advanceUntilIdle()
        val primero = viewModel.actual.mensaje!!
        viewModel.actualizarResumen()
        advanceUntilIdle()
        val segundo = viewModel.actual.mensaje!!
        viewModel.mensajeMostrado(primero.id)
        assertEquals(segundo, viewModel.actual.mensaje)
        viewModel.mensajeMostrado(segundo.id)
        assertNull(viewModel.actual.mensaje)
    }
}
