package com.example.pizzeriaapp.ui.inicio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidos
import com.example.pizzeriaapp.datos.repositorio.RepositorioResumen
import com.example.pizzeriaapp.ui.comun.GeneradorAvisos
import com.example.pizzeriaapp.ui.comun.Mensaje
import com.example.pizzeriaapp.ui.comun.Progreso
import com.example.pizzeriaapp.ui.comun.TITULO_CARGA_INICIAL
import com.example.pizzeriaapp.ui.comun.descripcion
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

const val TITULO_GENERAR_RESUMEN: String = "Generando resumen..."

/** Lo que dibuja el inicio. [resumen] es null mientras los datos se cargan por primera vez. */
data class EstadoInicio(
    val resumen: ResumenPizzeria? = null,
    val ultimoPedido: Pedido? = null,
    val progreso: Progreso? = null,
    val mensaje: Mensaje? = null,
) {
    val cargando: Boolean get() = resumen == null
    val ocupado: Boolean get() = progreso != null
}

/** Lo que la persona puede pedir en el inicio. La vista depende de esta interfaz, no del ViewModel. */
interface AccionesInicio {
    fun actualizarResumen()

    /** La vista avisa que ya mostró el mensaje [id], para no repetirlo al rotar la pantalla. */
    fun mensajeMostrado(id: Long)
}

/**
 * ViewModel de la pantalla de inicio: el resumen de la pizzería y el último pedido.
 * Solo conoce las interfaces de los repositorios que necesita, que recibe por el constructor.
 * El resumen se actualiza solo: el ViewModel observa los repositorios y publica cada cambio en
 * [estado] (LiveData), que la vista observa.
 */
class MainViewModel(
    private val repositorioResumen: RepositorioResumen,
    repositorioPedidos: RepositorioPedidos,
) : ViewModel(), AccionesInicio {
    private val estadoMutable = MutableLiveData(EstadoInicio())
    val estado: LiveData<EstadoInicio> = estadoMutable
    private val avisos = GeneradorAvisos()
    private var cargaIniciada = false

    init {
        viewModelScope.launch { repositorioResumen.resumen.collect { resumen -> publicar { copy(resumen = resumen) } } }
        viewModelScope.launch { repositorioPedidos.pedidos.collect { pedidos -> publicar { copy(ultimoPedido = pedidos.lastOrNull()) } } }
    }

    /**
     * Primera carga de datos. La vista la pide al mostrarse (no durante el splash del sistema), así
     * se ve el progreso completo. Las llamadas siguientes no hacen nada, por ejemplo al rotar.
     */
    fun cargarDatosIniciales() {
        if (cargaIniciada) return
        cargaIniciada = true
        cargar(TITULO_CARGA_INICIAL, mensajeFinal = null)
    }

    override fun actualizarResumen() {
        if (!estadoActual().ocupado) cargar(TITULO_GENERAR_RESUMEN, mensajeFinal = "Resumen actualizado.")
    }

    override fun mensajeMostrado(id: Long) {
        if (estadoActual().mensaje?.id == id) publicar { copy(mensaje = null) }
    }

    private fun cargar(titulo: String, mensajeFinal: String?) {
        // Se publica antes de lanzar la coroutine: el indicador aparece en el mismo cuadro del toque.
        publicar { copy(progreso = Progreso(titulo)) }
        viewModelScope.launch {
            var fallo = false
            repositorioResumen.actualizar()
                .catch {
                    fallo = true
                    publicar { copy(mensaje = avisos.error("No se pudieron cargar los datos.")) }
                }
                .collect { etapa -> publicar { copy(progreso = Progreso(titulo, etapa.descripcion(), etapa.fraccion)) } }
            publicar {
                copy(progreso = null, mensaje = if (!fallo && mensajeFinal != null) avisos.exito(mensajeFinal) else mensaje)
            }
        }
    }

    private inline fun publicar(cambio: EstadoInicio.() -> EstadoInicio) {
        estadoMutable.value = estadoActual().cambio()
    }

    private fun estadoActual(): EstadoInicio = estadoMutable.value ?: EstadoInicio()
}
