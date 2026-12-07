package com.example.pizzeriaapp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pizzeriaapp.ui.comun.DURACION_CAMBIO_PANTALLA_MS
import com.example.pizzeriaapp.ui.comun.DURACION_FADE_OUT_MS
import com.example.pizzeriaapp.ui.comun.ETIQUETA_AVISO_PROGRESO
import com.example.pizzeriaapp.ui.comun.ETIQUETA_CARGA_INICIAL
import com.example.pizzeriaapp.ui.comun.Seccion
import com.example.pizzeriaapp.ui.inicio.ETIQUETA_RESUMEN
import com.example.pizzeriaapp.ui.principal.ETIQUETA_BOTON_MENU
import com.example.pizzeriaapp.ui.principal.ETIQUETA_BOTON_VOLVER
import com.example.pizzeriaapp.ui.principal.ETIQUETA_OPCION_ACTUALIZAR
import com.example.pizzeriaapp.ui.registro.ETIQUETA_BOTON_CLIENTE
import com.example.pizzeriaapp.ui.registro.ETIQUETA_BOTON_PEDIDO
import com.example.pizzeriaapp.ui.registro.ETIQUETA_CAMPO_CORREO
import com.example.pizzeriaapp.ui.registro.ETIQUETA_CAMPO_DIRECCION
import com.example.pizzeriaapp.ui.registro.ETIQUETA_CAMPO_NOMBRE
import com.example.pizzeriaapp.ui.registro.ETIQUETA_CAMPO_TELEFONO
import com.example.pizzeriaapp.ui.consulta.etiquetaFiltro
import com.example.pizzeriaapp.datos.modelo.Categoria
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de punta a punta en el emulador: la app real, con sus vistas, ViewModels, repositorios y
 * fuente de datos conectados por el contenedor de dependencias (View ↔ ViewModel ↔ Model).
 * Revisan el menú, la navegación con Fade In/Out, el botón Atrás, los registros, la consulta de la
 * carta y que cada operación termine bien. Cómo se dibujan los indicadores y los estados se prueba
 * en VistasYEstadosTest, con estados controlados.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class PantallaPrincipalTest {
    private val regla = createAndroidComposeRule<MainActivity>()

    // Primero se reinician los datos y recién después se abre la actividad.
    @get:Rule
    val reglas: RuleChain = RuleChain.outerRule(ReglaDatosDeEjemplo()).around(regla)

    private val resumenInicial = "Hay 2 clientes registrados y 2 pedidos realizados."

    private fun esperarTexto(texto: String, milisegundos: Long = 5_000) =
        regla.waitUntilAtLeastOneExists(hasText(texto), milisegundos)

    private fun esperarSeccion(seccion: Seccion) {
        regla.waitUntilAtLeastOneExists(hasTestTag(seccion.etiqueta))
        regla.waitForIdle()
    }

    private fun abrirMenu() {
        regla.onNodeWithTag(ETIQUETA_BOTON_MENU).performClick()
        regla.waitUntilAtLeastOneExists(hasTestTag(Seccion.INICIO.etiquetaOpcionMenu))
    }

    private fun irPorMenuA(seccion: Seccion) {
        abrirMenu()
        regla.onNodeWithTag(seccion.etiquetaOpcionMenu).performClick()
        esperarSeccion(seccion)
    }

    private fun bajarHasta(seccion: Seccion, etiqueta: String) =
        regla.onNodeWithTag(seccion.etiquetaLista).performScrollToNode(hasTestTag(etiqueta))

    private fun escribir(etiqueta: String, texto: String) {
        bajarHasta(Seccion.CLIENTES, etiqueta)
        regla.onNodeWithTag(etiqueta).performTextInput(texto)
    }

    // ---------------------------------------------------------------- Paso 3: progreso

    @Test
    fun alAbrirLaAppTerminaLaCargaYMuestraElResumen() {
        // La carga simulada del módulo de datos dura unos 1,8 s.
        esperarTexto(resumenInicial, milisegundos = 10_000)
        regla.waitForIdle()
        // Al terminar, el indicador desaparece (Fade Out) y el inicio queda visible (Fade In).
        regla.onNodeWithTag(ETIQUETA_CARGA_INICIAL).assertDoesNotExist()
        regla.onNodeWithTag(ETIQUETA_RESUMEN).assertIsDisplayed()
        regla.onNodeWithText("Último cliente registrado: Luis Soto").assertIsDisplayed()
    }

    @Test
    fun actualizarResumenDesdeElMenuTerminaConAviso() {
        esperarTexto(resumenInicial)
        abrirMenu()
        regla.onNodeWithTag(ETIQUETA_OPCION_ACTUALIZAR).performClick()
        esperarTexto("Resumen actualizado.")
        regla.waitForIdle()
        regla.onNodeWithTag(ETIQUETA_AVISO_PROGRESO).assertDoesNotExist()
    }

    // ---------------------------------------------------------------- Paso 2: menú

    @Test
    fun menuMuestraLasSeccionesYMarcaLaActual() {
        esperarTexto(resumenInicial)
        abrirMenu()
        Seccion.entries.forEach { regla.onNodeWithTag(it.etiquetaOpcionMenu).assertIsDisplayed() }
        regla.onNodeWithTag(Seccion.INICIO.etiquetaOpcionMenu).assertIsSelected()
        regla.onNodeWithContentDescription("Sección actual").assertIsDisplayed()
        regla.onNodeWithTag(ETIQUETA_OPCION_ACTUALIZAR).assertIsDisplayed()
    }

    // ---------------------------------------------------------------- Paso 1: animaciones

    /** El reloj de Compose se controla a mano para revisar la transición a mitad de camino. */
    @Test
    fun menuNavegaAPedidosConFadeOutYFadeIn() {
        esperarTexto(resumenInicial)
        abrirMenu()
        regla.mainClock.autoAdvance = false
        regla.onNodeWithTag(Seccion.PEDIDOS.etiquetaOpcionMenu).performClick()
        regla.mainClock.advanceTimeBy(DURACION_FADE_OUT_MS / 2L)
        // A mitad del Fade Out conviven las dos secciones: inicio desvaneciéndose y pedidos por entrar.
        regla.onNodeWithTag(Seccion.INICIO.etiqueta).assertExists()
        regla.onNodeWithTag(Seccion.PEDIDOS.etiqueta).assertExists()
        regla.mainClock.advanceTimeBy(DURACION_CAMBIO_PANTALLA_MS.toLong())
        // Terminada la transición, el inicio salió de la pantalla y pedidos quedó visible.
        regla.onNodeWithTag(Seccion.INICIO.etiqueta).assertDoesNotExist()
        regla.onNodeWithTag(Seccion.PEDIDOS.etiqueta).assertIsDisplayed()
        regla.mainClock.autoAdvance = true
        regla.onNodeWithTag(ETIQUETA_BOTON_PEDIDO).assertIsDisplayed()
    }

    @Test
    fun botonVolverYAtrasDelSistemaRegresanAlInicio() {
        esperarTexto(resumenInicial)
        regla.onNodeWithTag(Seccion.INICIO.etiquetaLista).performScrollToNode(hasTestTag(Seccion.PRODUCTOS.etiquetaAcceso))
        regla.onNodeWithTag(Seccion.PRODUCTOS.etiquetaAcceso).performClick()
        esperarSeccion(Seccion.PRODUCTOS)
        regla.onNodeWithText("Margarita").assertIsDisplayed()
        regla.onNodeWithTag(ETIQUETA_BOTON_VOLVER).performClick()
        esperarSeccion(Seccion.INICIO)
        regla.onNodeWithTag(Seccion.PRODUCTOS.etiqueta).assertDoesNotExist()

        irPorMenuA(Seccion.CLIENTES)
        Espresso.pressBack()
        esperarSeccion(Seccion.INICIO)
        regla.onNodeWithTag(Seccion.CLIENTES.etiqueta).assertDoesNotExist()
        regla.onNodeWithTag(ETIQUETA_RESUMEN).assertIsDisplayed()
    }

    // ---------------------------------------------------------------- Paso 4: integración

    @Test
    fun registrarClienteDesdeSuSeccionActualizaElInicio() {
        esperarTexto(resumenInicial)
        irPorMenuA(Seccion.CLIENTES)
        escribir(ETIQUETA_CAMPO_NOMBRE, "Juan Pérez")
        escribir(ETIQUETA_CAMPO_CORREO, "juan@gmail.com")
        escribir(ETIQUETA_CAMPO_TELEFONO, "+56 9 1234 5678")
        bajarHasta(Seccion.CLIENTES, ETIQUETA_BOTON_CLIENTE)
        regla.onNodeWithTag(ETIQUETA_BOTON_CLIENTE).performClick()
        esperarTexto("Cliente Juan Pérez registrado.")
        regla.waitForIdle()
        regla.onNodeWithTag(ETIQUETA_AVISO_PROGRESO).assertDoesNotExist()
        regla.onNodeWithTag(ETIQUETA_BOTON_VOLVER).performClick()
        esperarSeccion(Seccion.INICIO)
        regla.onNodeWithText("Hay 3 clientes registrados y 2 pedidos realizados.").assertIsDisplayed()
        regla.onNodeWithText("Último cliente registrado: Juan Pérez").assertIsDisplayed()
    }

    @Test
    fun registrarPedidoDesdeElAccesoRapidoActualizaLosPedidos() {
        esperarTexto(resumenInicial)
        regla.onNodeWithTag(Seccion.INICIO.etiquetaLista).performScrollToNode(hasTestTag(Seccion.PEDIDOS.etiquetaAcceso))
        regla.onNodeWithTag(Seccion.PEDIDOS.etiquetaAcceso).performClick()
        esperarSeccion(Seccion.PEDIDOS)
        regla.onNodeWithTag(ETIQUETA_BOTON_PEDIDO).performClick()
        esperarTexto("Pedido #4 registrado para Luis Soto.")
        regla.onNodeWithText("Pedidos realizados (3)").assertIsDisplayed()
        Espresso.pressBack()
        esperarSeccion(Seccion.INICIO)
        regla.onNodeWithText("Hay 2 clientes registrados y 3 pedidos realizados.").assertIsDisplayed()
    }

    // ---------------------------------------------------------------- Ciclo de vida

    /** Recrear la actividad equivale a rotar la pantalla: el ViewModel y la sección se conservan. */
    @Test
    fun alRecrearLaActividadSeConservaLaSeccionSinRecargarNiRepetirAvisos() {
        val aviso = "Pedido #4 registrado para Luis Soto."
        esperarTexto(resumenInicial)
        irPorMenuA(Seccion.PEDIDOS)
        regla.onNodeWithTag(ETIQUETA_BOTON_PEDIDO).performClick()
        esperarTexto(aviso)
        // La Snackbar se cierra sola; recién entonces el aviso se da por visto.
        regla.waitUntilDoesNotExist(hasText(aviso), 10_000)
        regla.activityRule.scenario.recreate()
        esperarSeccion(Seccion.PEDIDOS)
        regla.onNodeWithTag(ETIQUETA_CARGA_INICIAL).assertDoesNotExist()
        regla.onNodeWithTag(Seccion.PEDIDOS.etiquetaLista).performScrollToNode(hasText("Pedidos realizados (3)"))
        regla.onNodeWithText("Pedidos realizados (3)").assertIsDisplayed()
        regla.onNodeWithText(aviso).assertDoesNotExist()
    }

    @Test
    fun correoInvalidoMuestraElErrorBajoSuCampo() {
        esperarTexto(resumenInicial)
        irPorMenuA(Seccion.CLIENTES)
        escribir(ETIQUETA_CAMPO_NOMBRE, "Diego")
        escribir(ETIQUETA_CAMPO_CORREO, "diego@duoc")
        escribir(ETIQUETA_CAMPO_TELEFONO, "+56 9 1234 5678")
        bajarHasta(Seccion.CLIENTES, ETIQUETA_BOTON_CLIENTE)
        regla.onNodeWithTag(ETIQUETA_BOTON_CLIENTE).performClick()
        regla.onNodeWithText("Usa el formato nombre@dominio.com.").assertIsDisplayed()
        // Con datos inválidos no se llega al módulo de datos: no aparece el progreso.
        regla.onNodeWithTag(ETIQUETA_AVISO_PROGRESO).assertDoesNotExist()
    }

    /** Guardar con la tecla "listo" del teclado: se registra y se quita el foco (se cierra el teclado). */
    @Test
    fun confirmarDesdeElTecladoGuardaYCierraElTeclado() {
        esperarTexto(resumenInicial)
        irPorMenuA(Seccion.CLIENTES)
        escribir(ETIQUETA_CAMPO_NOMBRE, "Camila Rojas")
        escribir(ETIQUETA_CAMPO_CORREO, "camila@gmail.com")
        escribir(ETIQUETA_CAMPO_TELEFONO, "9 8765 4321")
        escribir(ETIQUETA_CAMPO_DIRECCION, "Av. Matta 1234")
        regla.onNodeWithTag(ETIQUETA_CAMPO_DIRECCION).performImeAction()
        esperarTexto("Cliente Camila Rojas registrado.")
        regla.onNodeWithTag(ETIQUETA_CAMPO_DIRECCION).assertIsNotFocused()
    }

    // ---------------------------------------------------------------- Semana 7: vistas conectadas a sus ViewModels

    /** Productos usa el ConsultaViewModel: el filtro se guarda en el ViewModel y la vista solo lo dibuja. */
    @Test
    fun filtrarLaCartaPorCategoriaMuestraSoloEsaCategoria() {
        esperarTexto(resumenInicial)
        irPorMenuA(Seccion.PRODUCTOS)
        regla.onNodeWithText("Mostrando 7 de 7 productos. Los marcados con promoción tienen descuento al pedirlos.").assertIsDisplayed()
        regla.onNodeWithTag(etiquetaFiltro(Categoria.BEBIDA)).performClick()
        esperarTexto("Mostrando 1 de 7 productos. Los marcados con promoción tienen descuento al pedirlos.")
        regla.onNodeWithTag(etiquetaFiltro(Categoria.BEBIDA)).assertIsSelected()
        regla.onNodeWithText("Bebida 1,5 L").assertIsDisplayed()
        regla.onNodeWithText("Margarita").assertDoesNotExist()
        // El filtro vive en el ViewModel: sobrevive a la rotación (recrear la actividad).
        regla.activityRule.scenario.recreate()
        esperarSeccion(Seccion.PRODUCTOS)
        regla.onNodeWithTag(etiquetaFiltro(Categoria.BEBIDA)).assertIsSelected()
        regla.onNodeWithTag(etiquetaFiltro(null)).performClick()
        esperarTexto("Mostrando 7 de 7 productos. Los marcados con promoción tienen descuento al pedirlos.")
    }

    /** Un cliente registrado con el RegistroViewModel queda elegido en el formulario de pedidos. */
    @Test
    fun unClienteRegistradoQuedaElegidoParaElNuevoPedido() {
        esperarTexto(resumenInicial)
        irPorMenuA(Seccion.CLIENTES)
        escribir(ETIQUETA_CAMPO_NOMBRE, "Camila Rojas")
        escribir(ETIQUETA_CAMPO_CORREO, "camila@gmail.com")
        escribir(ETIQUETA_CAMPO_TELEFONO, "9 8765 4321")
        bajarHasta(Seccion.CLIENTES, ETIQUETA_BOTON_CLIENTE)
        regla.onNodeWithTag(ETIQUETA_BOTON_CLIENTE).performClick()
        esperarTexto("Cliente Camila Rojas registrado.")
        irPorMenuA(Seccion.PEDIDOS)
        regla.onNodeWithTag(ETIQUETA_BOTON_PEDIDO).performClick()
        esperarTexto("Pedido #4 registrado para Camila Rojas.")
    }
}
