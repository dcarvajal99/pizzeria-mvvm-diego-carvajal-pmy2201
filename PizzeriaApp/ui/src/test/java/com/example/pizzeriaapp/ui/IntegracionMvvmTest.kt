package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.logica.crearPizzeriaDeEjemplo
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.datos.repositorio.RepositorioClientesLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioResumenLocal
import com.example.pizzeriaapp.ui.consulta.ConsultaViewModel
import com.example.pizzeriaapp.ui.inicio.MainViewModel
import com.example.pizzeriaapp.ui.registro.CampoCliente
import com.example.pizzeriaapp.ui.registro.RegistroViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

/**
 * Integración Model ↔ ViewModel: los tres ViewModels con la fuente de datos y los repositorios
 * reales, conectados como en la app (los repositorios comparten la misma fuente). Lo que una
 * pantalla registra debe aparecer en las demás sin que nadie se lo avise.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class IntegracionMvvmTest {
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    @get:Rule
    val reglaCoroutines = ReglaCoroutines()

    private val fuente by lazy {
        FuenteDatosLocal(crearPizzeriaDeEjemplo(), reglaCoroutines.despachador, latencia = 400.milliseconds)
    }
    private val clientes by lazy { RepositorioClientesLocal(fuente) }
    private val productos by lazy { RepositorioProductosLocal(fuente) }
    private val pedidos by lazy { RepositorioPedidosLocal(fuente) { LocalDate.of(2026, 1, 15) } }

    // lazy: los ViewModels se crean dentro de la prueba, cuando el hilo principal ya es el de prueba.
    private val main by lazy { MainViewModel(RepositorioResumenLocal(fuente), pedidos) }
    private val registro by lazy { RegistroViewModel(clientes, productos, pedidos) }
    private val consulta by lazy { ConsultaViewModel(productos) }

    private fun cargar() {
        registro
        consulta
        main.cargarDatosIniciales()
    }

    @Test
    fun laCargaInicialLlenaLasTresPantallas() = runTest(reglaCoroutines.despachador) {
        cargar()
        advanceUntilIdle()
        // Tres lecturas de 400 ms en la fuente de datos.
        assertEquals(1_200L, currentTime)
        assertEquals(ResumenPizzeria(2, 2, "Luis Soto"), main.estado.value?.resumen)
        assertNull(main.estado.value?.progreso)
        assertEquals(listOf("Ana Pérez", "Luis Soto"), registro.estado.value?.clientes?.map { it.nombre })
        assertEquals(7, consulta.estado.value?.totalCarta)
    }

    @Test
    fun unClienteRegistradoApareceEnElResumenDelInicioYEnElPedido() = runTest(reglaCoroutines.despachador) {
        cargar()
        advanceUntilIdle()
        registro.cambiarCampo(CampoCliente.NOMBRE, "Juan Pérez")
        registro.cambiarCampo(CampoCliente.CORREO, "juan@gmail.com")
        registro.cambiarCampo(CampoCliente.TELEFONO, "+56 9 1234 5678")
        registro.registrarCliente()
        advanceUntilIdle()
        assertEquals(ResumenPizzeria(3, 2, "Juan Pérez"), main.estado.value?.resumen)
        assertEquals("Juan Pérez", registro.estado.value?.clienteElegido?.nombre)
        assertEquals("+56 9 1234 5678", registro.estado.value?.clientes?.last()?.telefono)
    }

    @Test
    fun unPedidoRegistradoActualizaElInicioYElListado() = runTest(reglaCoroutines.despachador) {
        cargar()
        advanceUntilIdle()
        registro.registrarPedido()
        advanceUntilIdle()
        assertEquals(4, main.estado.value?.ultimoPedido?.id)
        assertEquals("Luis Soto", main.estado.value?.ultimoPedido?.cliente?.nombre)
        assertEquals(3, main.estado.value?.resumen?.totalPedidos)
        assertEquals(3, registro.estado.value?.pedidos?.size)
        assertEquals("Pedido #4 registrado para Luis Soto.", registro.estado.value?.mensaje?.texto)
    }

    @Test
    fun unClienteDuplicadoSeAvisaYNoCambiaNingunaPantalla() = runTest(reglaCoroutines.despachador) {
        cargar()
        advanceUntilIdle()
        registro.cambiarCampo(CampoCliente.NOMBRE, "ANA PÉREZ")
        registro.cambiarCampo(CampoCliente.CORREO, "ana@pizzeria.cl")
        registro.cambiarCampo(CampoCliente.TELEFONO, "9 0000 0000")
        registro.registrarCliente()
        advanceUntilIdle()
        assertEquals("Ana Pérez ya está registrado con ese correo.", registro.estado.value?.mensaje?.texto)
        assertTrue(registro.estado.value!!.mensaje!!.esError)
        assertEquals(ResumenPizzeria(2, 2, "Luis Soto"), main.estado.value?.resumen)
        assertEquals(2, registro.estado.value?.clientes?.size)
    }

    @Test
    fun filtrarLaCartaNoAfectaAlFormularioDePedidos() = runTest(reglaCoroutines.despachador) {
        cargar()
        advanceUntilIdle()
        consulta.filtrar(Categoria.BEBIDA)
        assertEquals(7, registro.estado.value?.carta?.size)
        assertEquals(1, consulta.estado.value?.grupos?.size)
    }
}
