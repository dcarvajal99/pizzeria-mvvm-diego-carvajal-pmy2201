package com.example.pizzeriaapp

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pizzeriaapp.datos.logica.crearPizzeriaDeEjemplo
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.ui.comun.DURACION_CAMBIO_PANTALLA_MS
import com.example.pizzeriaapp.ui.comun.DURACION_FADE_OUT_MS
import com.example.pizzeriaapp.ui.comun.ETIQUETA_AVISO_PROGRESO
import com.example.pizzeriaapp.ui.comun.ETIQUETA_CARGA_INICIAL
import com.example.pizzeriaapp.ui.comun.Progreso
import com.example.pizzeriaapp.ui.comun.Seccion
import com.example.pizzeriaapp.ui.comun.TITULO_CARGA_INICIAL
import com.example.pizzeriaapp.ui.consulta.AccionesConsulta
import com.example.pizzeriaapp.ui.consulta.EstadoConsulta
import com.example.pizzeriaapp.ui.consulta.GrupoProductos
import com.example.pizzeriaapp.ui.consulta.PantallaProductos
import com.example.pizzeriaapp.ui.consulta.etiquetaFiltro
import com.example.pizzeriaapp.ui.inicio.AccionesInicio
import com.example.pizzeriaapp.ui.inicio.ETIQUETA_BOTON_ACTUALIZAR
import com.example.pizzeriaapp.ui.inicio.ETIQUETA_RESUMEN
import com.example.pizzeriaapp.ui.inicio.EstadoInicio
import com.example.pizzeriaapp.ui.inicio.TITULO_GENERAR_RESUMEN
import com.example.pizzeriaapp.ui.principal.ETIQUETA_BOTON_MENU
import com.example.pizzeriaapp.ui.principal.PantallaPrincipal
import com.example.pizzeriaapp.ui.registro.AccionesRegistro
import com.example.pizzeriaapp.ui.registro.CampoCliente
import com.example.pizzeriaapp.ui.registro.ETIQUETA_BOTON_CLIENTE
import com.example.pizzeriaapp.ui.registro.ETIQUETA_CAMPO_CORREO
import com.example.pizzeriaapp.ui.registro.EstadoRegistro
import com.example.pizzeriaapp.ui.registro.FormularioCliente
import com.example.pizzeriaapp.ui.registro.PantallaClientes
import com.example.pizzeriaapp.ui.registro.TITULO_REGISTRAR_PEDIDO
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.utilidades.ErroresCliente
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Las vistas reciben el estado que publicaría cada ViewModel y avisan las acciones de la persona.
 * Aquí se les entregan estados de ejemplo y acciones que solo se anotan: así se comprueba que la
 * vista dibuja exactamente su estado y que no decide nada por su cuenta. Al controlar también el
 * reloj de Compose, el resultado no depende de cuánto tarde el emulador.
 */
@RunWith(AndroidJUnit4::class)
class VistasYEstadosTest {
    @get:Rule
    val regla = createComposeRule()

    private val pizzeria = crearPizzeriaDeEjemplo()
    private val inicioCargado = EstadoInicio(resumen = ResumenPizzeria(2, 2, "Luis Soto"), ultimoPedido = pizzeria.pedidosActivos.last())
    private val registroCargado = EstadoRegistro(
        clientes = pizzeria.clientes, carta = pizzeria.carta, pedidos = pizzeria.pedidosActivos,
    )
    private val consultaCargada = EstadoConsulta(
        categorias = pizzeria.carta.map { it.categoria }.distinct(),
        grupos = pizzeria.carta.groupBy { it.categoria }.map { (categoria, productos) -> GrupoProductos(categoria, productos) },
        totalCarta = pizzeria.carta.size,
    )

    /** Acciones que no hacen nada salvo anotar lo que la vista pidió. */
    private val pedidas = mutableListOf<String>()
    private val accionesInicio = object : AccionesInicio {
        override fun actualizarResumen() { pedidas += "actualizarResumen" }
        override fun mensajeMostrado(id: Long) = Unit
    }
    private val accionesRegistro = object : AccionesRegistro {
        override fun cambiarCampo(campo: CampoCliente, valor: String) { pedidas += "cambiarCampo($campo, $valor)" }
        override fun registrarCliente() { pedidas += "registrarCliente" }
        override fun elegirCliente(indice: Int) { pedidas += "elegirCliente($indice)" }
        override fun elegirProducto(indice: Int) { pedidas += "elegirProducto($indice)" }
        override fun cambiarCantidad(diferencia: Int) { pedidas += "cambiarCantidad($diferencia)" }
        override fun registrarPedido() { pedidas += "registrarPedido" }
        override fun mensajeMostrado(id: Long) = Unit
    }
    private val accionesConsulta = object : AccionesConsulta {
        override fun filtrar(categoria: Categoria?) { pedidas += "filtrar($categoria)" }
    }

    private fun mostrarPrincipal(inicio: EstadoInicio, registro: EstadoRegistro = registroCargado): Pair<MutableState<EstadoInicio>, MutableState<EstadoRegistro>> {
        val estadoInicio = mutableStateOf(inicio)
        val estadoRegistro = mutableStateOf(registro)
        regla.setContent {
            PizzeriaAppTheme {
                PantallaPrincipal(
                    estadoInicio.value, estadoRegistro.value, consultaCargada,
                    accionesInicio, accionesRegistro, accionesConsulta,
                )
            }
        }
        return estadoInicio to estadoRegistro
    }

    // ---------------------------------------------------------------- Progreso y animaciones (semana 6)

    @Test
    fun cargaInicialMuestraElMensajeLaEtapaYSuAvance() {
        mostrarPrincipal(EstadoInicio(progreso = Progreso(TITULO_CARGA_INICIAL, "Paso 2 de 4 · Leyendo la carta", 0.5f)))
        regla.onNodeWithTag(ETIQUETA_CARGA_INICIAL).assertIsDisplayed()
        regla.onNodeWithText("Cargando datos...").assertIsDisplayed()
        regla.onNodeWithText("Paso 2 de 4 · Leyendo la carta").assertIsDisplayed()
        regla.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.5f, 0f..1f))).assertIsDisplayed()
        // Sin datos todavía no hay secciones a las que ir: el menú aparece cuando terminan de cargar.
        regla.onNodeWithTag(ETIQUETA_BOTON_MENU).assertDoesNotExist()
    }

    /** Al terminar la carga, el indicador hace Fade Out y el inicio entra con Fade In. */
    @Test
    fun alLlegarElResumenLaCargaSeDesvaneceYElInicioAparece() {
        val (inicio, _) = mostrarPrincipal(EstadoInicio(progreso = Progreso(TITULO_CARGA_INICIAL, "Paso 4 de 4 · Calculando el resumen", 1f)))
        regla.waitForIdle()
        regla.mainClock.autoAdvance = false
        inicio.value = inicioCargado
        regla.mainClock.advanceTimeBy(DURACION_FADE_OUT_MS / 2L)
        regla.onNodeWithTag(ETIQUETA_CARGA_INICIAL).assertExists()
        regla.onNodeWithTag(Seccion.INICIO.etiqueta).assertExists()
        regla.mainClock.advanceTimeBy(DURACION_CAMBIO_PANTALLA_MS.toLong())
        regla.onNodeWithTag(ETIQUETA_CARGA_INICIAL).assertDoesNotExist()
        regla.onNodeWithTag(ETIQUETA_RESUMEN).assertIsDisplayed()
        regla.mainClock.autoAdvance = true
        regla.onNodeWithTag(ETIQUETA_BOTON_MENU).assertIsDisplayed()
    }

    @Test
    fun elProgresoDeOtroViewModelTambienSeAvisaYBloqueaLosBotones() {
        val (_, registro) = mostrarPrincipal(inicioCargado)
        regla.onNodeWithTag(ETIQUETA_AVISO_PROGRESO).assertDoesNotExist()
        regla.onNodeWithTag(ETIQUETA_BOTON_ACTUALIZAR).assertIsEnabled()

        // El RegistroViewModel publica que está registrando un pedido.
        registro.value = registroCargado.copy(progreso = Progreso(TITULO_REGISTRAR_PEDIDO))
        regla.onNodeWithTag(ETIQUETA_AVISO_PROGRESO).assertIsDisplayed()
        regla.onNodeWithText(TITULO_REGISTRAR_PEDIDO).assertIsDisplayed()
        regla.onNodeWithTag(ETIQUETA_BOTON_ACTUALIZAR).assertIsNotEnabled()

        registro.value = registroCargado
        regla.onNodeWithTag(ETIQUETA_AVISO_PROGRESO).assertDoesNotExist()
        regla.onNodeWithTag(ETIQUETA_BOTON_ACTUALIZAR).assertIsEnabled()
    }

    @Test
    fun generandoResumenMuestraLaEtapaYElAvance() {
        mostrarPrincipal(inicioCargado.copy(progreso = Progreso(TITULO_GENERAR_RESUMEN, "Paso 3 de 4 · Leyendo pedidos", 0.75f)))
        regla.onNodeWithText("Generando resumen...").assertIsDisplayed()
        regla.onNodeWithText("Paso 3 de 4 · Leyendo pedidos").assertIsDisplayed()
        regla.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.75f, 0f..1f))).assertIsDisplayed()
    }

    // ---------------------------------------------------------------- Vistas simples (semana 7)

    @Test
    fun elInicioDibujaElResumenDelEstadoYPideActualizarAlViewModel() {
        mostrarPrincipal(inicioCargado.copy(resumen = ResumenPizzeria(5, 9, "Camila Rojas")))
        regla.onNodeWithText("Hay 5 clientes registrados y 9 pedidos realizados.").assertIsDisplayed()
        regla.onNodeWithText("Último cliente registrado: Camila Rojas").assertIsDisplayed()
        regla.onNodeWithTag(ETIQUETA_BOTON_ACTUALIZAR).performClick()
        regla.runOnIdle { assertEquals(listOf("actualizarResumen"), pedidas) }
    }

    /** El formulario no valida: muestra los errores que trae el estado y entrega cada cambio al ViewModel. */
    @Test
    fun elFormularioMuestraLosErroresDelEstadoYEntregaLoEscrito() {
        val estado = mutableStateOf(
            registroCargado.copy(
                formularioCliente = FormularioCliente(correo = "diego@duoc", errores = ErroresCliente(correo = "Usa el formato nombre@dominio.com.")),
            ),
        )
        // Como haría el ViewModel: anota la acción y publica el texto nuevo en el estado.
        val acciones = object : AccionesRegistro by accionesRegistro {
            override fun cambiarCampo(campo: CampoCliente, valor: String) {
                accionesRegistro.cambiarCampo(campo, valor)
                estado.value = estado.value.copy(formularioCliente = estado.value.formularioCliente.copy(correo = valor))
            }
        }
        regla.setContent { PizzeriaAppTheme { PantallaClientes(estado.value, ocupado = false, acciones = acciones) } }
        regla.onNodeWithText("Usa el formato nombre@dominio.com.").assertIsDisplayed()
        regla.onNodeWithTag(ETIQUETA_CAMPO_CORREO).assertTextContains("diego@duoc")
        regla.onNodeWithTag(ETIQUETA_CAMPO_CORREO).performTextReplacement("diego@duoc.cl")
        regla.onNodeWithTag(ETIQUETA_BOTON_CLIENTE).performClick()
        regla.runOnIdle {
            assertEquals(listOf("cambiarCampo(CORREO, diego@duoc.cl)", "registrarCliente"), pedidas)
        }
    }

    @Test
    fun laCartaDibujaElFiltroElegidoYAvisaElNuevo() {
        val soloBebidas = consultaCargada.copy(
            filtro = Categoria.BEBIDA,
            grupos = consultaCargada.grupos.filter { it.categoria == Categoria.BEBIDA },
        )
        regla.setContent { PizzeriaAppTheme { PantallaProductos(soloBebidas, accionesConsulta) } }
        regla.onNodeWithTag(etiquetaFiltro(Categoria.BEBIDA)).assertIsSelected()
        regla.onNodeWithText("Mostrando 1 de 7 productos. Los marcados con promoción tienen descuento al pedirlos.").assertIsDisplayed()
        regla.onNodeWithText("Margarita").assertDoesNotExist()
        regla.onNodeWithTag(etiquetaFiltro(Categoria.PIZZA)).performClick()
        regla.runOnIdle { assertEquals(listOf("filtrar(PIZZA)"), pedidas) }
    }
}
