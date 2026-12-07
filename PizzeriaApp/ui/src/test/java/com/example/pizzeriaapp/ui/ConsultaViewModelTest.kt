package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.ui.consulta.ConsultaViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** ConsultaViewModel con un repositorio falso: la carta agrupada y filtrada por categoría. */
@OptIn(ExperimentalCoroutinesApi::class)
class ConsultaViewModelTest {
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    @get:Rule
    val reglaCoroutines = ReglaCoroutines()

    private val productos = RepositorioProductosFalso()
    private val ConsultaViewModel.actual get() = estado.value!!

    @Test
    fun agrupaLaCartaPorCategoriaEnElOrdenDeLaCarta() = runTest(reglaCoroutines.despachador) {
        val viewModel = ConsultaViewModel(productos)
        runCurrent()
        val estado = viewModel.actual
        assertNull(estado.filtro)
        assertEquals(CARTA_DE_EJEMPLO.map { it.categoria }.distinct(), estado.categorias)
        assertEquals(estado.categorias, estado.grupos.map { it.categoria })
        assertEquals(7, estado.totalMostrados)
        assertEquals(7, estado.totalCarta)
    }

    @Test
    fun filtrarMuestraSoloUnaCategoriaYTodasVuelveAMostrarLaCarta() = runTest(reglaCoroutines.despachador) {
        val viewModel = ConsultaViewModel(productos)
        runCurrent()
        viewModel.filtrar(Categoria.PIZZA)
        assertEquals(Categoria.PIZZA, viewModel.actual.filtro)
        assertEquals(listOf(Categoria.PIZZA), viewModel.actual.grupos.map { it.categoria })
        assertEquals(CARTA_DE_EJEMPLO.count { it.categoria == Categoria.PIZZA }, viewModel.actual.totalMostrados)
        viewModel.filtrar(null)
        assertEquals(7, viewModel.actual.totalMostrados)
    }

    @Test
    fun elFiltroSeConservaSiLaCartaCambia() = runTest(reglaCoroutines.despachador) {
        val viewModel = ConsultaViewModel(productos)
        runCurrent()
        viewModel.filtrar(Categoria.BEBIDA)
        productos.flujo.value = CARTA_DE_EJEMPLO.filter { it.categoria != Categoria.COMBO }
        runCurrent()
        assertEquals(Categoria.BEBIDA, viewModel.actual.filtro)
        assertEquals(6, viewModel.actual.totalCarta)
        assertEquals(listOf(Categoria.BEBIDA), viewModel.actual.grupos.map { it.categoria })
    }
}
