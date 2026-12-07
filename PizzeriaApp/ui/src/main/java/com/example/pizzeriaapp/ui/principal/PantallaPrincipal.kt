package com.example.pizzeriaapp.ui.principal

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.pizzeriaapp.ui.R
import com.example.pizzeriaapp.ui.comun.AvisoProgreso
import com.example.pizzeriaapp.ui.comun.DURACION_FADE_IN_MS
import com.example.pizzeriaapp.ui.comun.DURACION_FADE_OUT_MS
import com.example.pizzeriaapp.ui.comun.Mensaje
import com.example.pizzeriaapp.ui.comun.PantallaCarga
import com.example.pizzeriaapp.ui.comun.Progreso
import com.example.pizzeriaapp.ui.comun.Seccion
import com.example.pizzeriaapp.ui.comun.entradaAviso
import com.example.pizzeriaapp.ui.comun.fadeInPantalla
import com.example.pizzeriaapp.ui.comun.fadeOutPantalla
import com.example.pizzeriaapp.ui.comun.salidaAviso
import com.example.pizzeriaapp.ui.consulta.AccionesConsulta
import com.example.pizzeriaapp.ui.consulta.ConsultaViewModel
import com.example.pizzeriaapp.ui.consulta.EstadoConsulta
import com.example.pizzeriaapp.ui.consulta.PantallaProductos
import com.example.pizzeriaapp.ui.inicio.AccionesInicio
import com.example.pizzeriaapp.ui.inicio.EstadoInicio
import com.example.pizzeriaapp.ui.inicio.MainViewModel
import com.example.pizzeriaapp.ui.inicio.PantallaInicio
import com.example.pizzeriaapp.ui.registro.AccionesRegistro
import com.example.pizzeriaapp.ui.registro.EstadoRegistro
import com.example.pizzeriaapp.ui.registro.PantallaClientes
import com.example.pizzeriaapp.ui.registro.PantallaPedidos
import com.example.pizzeriaapp.ui.registro.RegistroViewModel

const val ETIQUETA_BOTON_VOLVER: String = "boton_volver"

/**
 * Une cada vista con su ViewModel: observa el LiveData de los tres y les entrega las acciones de la
 * persona. Es el único Composable que conoce los ViewModels; las pantallas reciben estado y acciones.
 */
@Composable
fun PantallaPrincipal(
    mainViewModel: MainViewModel,
    registroViewModel: RegistroViewModel,
    consultaViewModel: ConsultaViewModel,
    modifier: Modifier = Modifier,
) {
    val inicio by mainViewModel.estado.observeAsState(EstadoInicio())
    val registro by registroViewModel.estado.observeAsState(EstadoRegistro())
    val consulta by consultaViewModel.estado.observeAsState(EstadoConsulta())
    LaunchedEffect(mainViewModel) { mainViewModel.cargarDatosIniciales() }
    PantallaPrincipal(inicio, registro, consulta, mainViewModel, registroViewModel, consultaViewModel, modifier)
}

/**
 * Estructura común de la app (semana 6): barra superior con el menú desplegable, secciones que
 * entran con Fade In y salen con Fade Out, carga inicial y aviso de progreso. Recibe el estado de
 * cada ViewModel y sus acciones como interfaces, así se puede probar con estados de ejemplo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    inicio: EstadoInicio,
    registro: EstadoRegistro,
    consulta: EstadoConsulta,
    accionesInicio: AccionesInicio,
    accionesRegistro: AccionesRegistro,
    accionesConsulta: AccionesConsulta,
    modifier: Modifier = Modifier,
) {
    var seccion by rememberSaveable { mutableStateOf(Seccion.INICIO) }
    val irA: (Seccion) -> Unit = { seccion = it }
    // El botón Atrás del sistema vuelve al inicio con el mismo Fade Out / Fade In que el menú.
    BackHandler(enabled = seccion != Seccion.INICIO) { seccion = Seccion.INICIO }

    // Una operación en curso en cualquier ViewModel deshabilita los botones de las demás pantallas.
    val ocupado = inicio.ocupado || registro.ocupado
    val progreso = inicio.progreso ?: registro.progreso
    // Último progreso mostrado: el aviso conserva su texto mientras se desvanece.
    var ultimoProgreso by remember { mutableStateOf<Progreso?>(null) }
    LaunchedEffect(progreso) { progreso?.let { ultimoProgreso = it } }

    val avisos = remember { SnackbarHostState() }
    MostrarMensaje(inicio.mensaje, avisos, accionesInicio::mensajeMostrado)
    MostrarMensaje(registro.mensaje, avisos, accionesRegistro::mensajeMostrado)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        // Con el teclado abierto, la lista se achica y la Snackbar sube sobre él en vez de quedar tapadas.
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.union(WindowInsets.ime),
        topBar = {
            TopAppBar(
                title = { TituloBarra(seccion) },
                navigationIcon = {
                    AnimatedVisibility(
                        visible = seccion != Seccion.INICIO,
                        enter = fadeIn(tween(DURACION_FADE_IN_MS)),
                        exit = fadeOut(tween(DURACION_FADE_OUT_MS)),
                    ) {
                        IconButton(onClick = { seccion = Seccion.INICIO }, modifier = Modifier.testTag(ETIQUETA_BOTON_VOLVER)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al inicio")
                        }
                    }
                },
                actions = {
                    // El menú aparece cuando ya hay datos que mostrar en las secciones.
                    AnimatedVisibility(visible = !inicio.cargando, enter = fadeIn(tween(DURACION_FADE_IN_MS)), exit = fadeOut()) {
                        MenuPrincipal(
                            seccionActual = seccion,
                            ocupado = ocupado,
                            alElegirSeccion = irA,
                            alActualizarResumen = accionesInicio::actualizarResumen,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        snackbarHost = {
            SnackbarHost(avisos) { datos ->
                val esError = (datos.visuals as? Aviso)?.esError == true
                Snackbar(
                    snackbarData = datos,
                    containerColor = if (esError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.inverseSurface,
                    contentColor = if (esError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.inverseOnSurface,
                )
            }
        },
    ) { relleno ->
        Column(modifier = Modifier.padding(relleno).consumeWindowInsets(relleno).fillMaxSize()) {
            // Notificación de progreso de las operaciones (generar resumen, registrar cliente o pedido).
            AnimatedVisibility(visible = !inicio.cargando && progreso != null, enter = entradaAviso, exit = salidaAviso) {
                (progreso ?: ultimoProgreso)?.let { AvisoProgreso(it) }
            }
            AreaSecciones(
                seccion = seccion,
                inicio = inicio,
                registro = registro,
                consulta = consulta,
                ocupado = ocupado,
                progresoCarga = inicio.progreso ?: ultimoProgreso,
                irA = irA,
                accionesInicio = accionesInicio,
                accionesRegistro = accionesRegistro,
                accionesConsulta = accionesConsulta,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

/** Carga inicial y secciones, apiladas: solo la visible ocupa la pantalla (las demás se desvanecen). */
@Composable
private fun AreaSecciones(
    seccion: Seccion,
    inicio: EstadoInicio,
    registro: EstadoRegistro,
    consulta: EstadoConsulta,
    ocupado: Boolean,
    progresoCarga: Progreso?,
    irA: (Seccion) -> Unit,
    accionesInicio: AccionesInicio,
    accionesRegistro: AccionesRegistro,
    accionesConsulta: AccionesConsulta,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        // Fade In al iniciar: la pantalla de carga aparece suavemente al abrir la app.
        // MutableTransitionState parte en false para que la animación corra desde el primer cuadro.
        val cargaVisible = remember { MutableTransitionState(false) }
        cargaVisible.targetState = inicio.cargando
        AnimatedVisibility(visibleState = cargaVisible, enter = fadeIn(tween(DURACION_FADE_IN_MS)), exit = fadeOutPantalla) {
            PantallaCarga(progresoCarga)
        }
        // Cada sección conserva su estado (desplazamiento) mientras no está visible.
        val estadosGuardados = rememberSaveableStateHolder()
        Seccion.entries.forEach { opcion ->
            // Cuando llegan los datos, la sección actual entra con Fade In. Al cambiar de
            // sección, la anterior sale con Fade Out y la nueva entra con Fade In.
            AnimatedVisibility(
                visible = !inicio.cargando && opcion == seccion,
                enter = fadeInPantalla,
                exit = fadeOutPantalla,
                modifier = Modifier.testTag(opcion.etiqueta),
            ) {
                estadosGuardados.SaveableStateProvider(opcion.name) {
                    when (opcion) {
                        Seccion.INICIO -> PantallaInicio(inicio, ocupado, accionesInicio, irA)
                        Seccion.CLIENTES -> PantallaClientes(registro, ocupado, accionesRegistro)
                        Seccion.PRODUCTOS -> PantallaProductos(consulta, accionesConsulta)
                        Seccion.PEDIDOS -> PantallaPedidos(registro, ocupado, accionesRegistro)
                    }
                }
            }
        }
    }
}

/** Aviso de la Snackbar; recuerda si es un error para pintarlo en rojo. */
private class Aviso(override val message: String, val esError: Boolean) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction: Boolean = true
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

/**
 * Muestra [mensaje] en la Snackbar y, recién cuando se cierra, avisa al ViewModel que ya se vio:
 * así no se repite al rotar la pantalla.
 */
@Composable
private fun MostrarMensaje(mensaje: Mensaje?, avisos: SnackbarHostState, alMostrar: (Long) -> Unit) {
    LaunchedEffect(mensaje?.id) {
        val actual = mensaje ?: return@LaunchedEffect
        avisos.showSnackbar(Aviso(actual.texto, actual.esError))
        alMostrar(actual.id)
    }
}

/** El título de la barra también cambia con un fundido. */
@Composable
private fun TituloBarra(seccion: Seccion) {
    AnimatedContent(
        targetState = seccion,
        transitionSpec = { fadeIn(tween(DURACION_FADE_IN_MS)) togetherWith fadeOut(tween(DURACION_FADE_OUT_MS)) },
        label = "titulo",
    ) { actual ->
        Text(
            text = if (actual == Seccion.INICIO) stringResource(R.string.titulo_app) else actual.titulo,
            fontWeight = FontWeight.Bold,
        )
    }
}
