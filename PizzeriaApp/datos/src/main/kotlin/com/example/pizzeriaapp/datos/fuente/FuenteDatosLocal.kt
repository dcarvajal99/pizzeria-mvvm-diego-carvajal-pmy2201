package com.example.pizzeriaapp.datos.fuente

import com.example.pizzeriaapp.datos.logica.Pizzeria
import com.example.pizzeriaapp.datos.logica.crearPizzeriaDeEjemplo
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Producto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.time.Duration

/** Fotografía inmutable de los datos guardados. Cada cambio publica una nueva. */
data class Instantanea(val clientes: List<Cliente>, val carta: List<Producto>, val pedidos: List<Pedido>)

/** Etapas de la carga de datos. La interfaz muestra cuál está en curso y cuánto falta. */
enum class EtapaCarga {
    CLIENTES, CARTA, PEDIDOS, RESUMEN;

    /** Posición de la etapa, de 1 a 4. */
    val numero: Int get() = ordinal + 1

    /** Avance total al llegar a la etapa: 0,25; 0,5; 0,75 y 1. */
    val fraccion: Float get() = numero.toFloat() / entries.size
}

/**
 * Fuente de datos local: la pizzería guardada en memoria, que hace de base de datos de la app.
 * Su única responsabilidad es guardar y entregar los datos de forma segura entre coroutines:
 * el Mutex impide dos cambios a la vez y [datos] publica una [Instantanea] después de cada uno.
 * Los repositorios la usan; los ViewModels y las vistas no la conocen.
 *
 * [latencia] simula el tiempo de acceso a una base de datos real: la carga la espera en cada
 * etapa de lectura y cada cambio la espera una vez. Vale cero en las pruebas.
 */
class FuenteDatosLocal(
    private val pizzeria: Pizzeria = crearPizzeriaDeEjemplo(),
    private val despachador: CoroutineDispatcher = Dispatchers.Default,
    private val latencia: Duration = Duration.ZERO,
) {
    private val bloqueo = Mutex()
    private val datosMutables = MutableStateFlow<Instantanea?>(null)

    /** null hasta la primera carga; después, siempre los datos vigentes. */
    val datos: StateFlow<Instantanea?> = datosMutables.asStateFlow()

    /** Lee clientes, carta y pedidos, avisando cada etapa, y publica el resultado en [datos]. */
    fun cargar(): Flow<EtapaCarga> = flow {
        bloqueo.withLock {
            emit(EtapaCarga.CLIENTES)
            delay(latencia)
            val clientes = pizzeria.clientes
            emit(EtapaCarga.CARTA)
            delay(latencia)
            val carta = pizzeria.carta
            emit(EtapaCarga.PEDIDOS)
            delay(latencia)
            datosMutables.value = Instantanea(clientes, carta, pizzeria.pedidosActivos)
        }
    }.flowOn(despachador)

    /** Aplica [cambio] sobre la pizzería, sin otro cambio a la vez, y publica los datos nuevos. */
    suspend fun <T> modificar(cambio: Pizzeria.() -> T): T = withContext(despachador) {
        bloqueo.withLock {
            delay(latencia)
            val resultado = pizzeria.cambio()
            datosMutables.value = Instantanea(pizzeria.clientes, pizzeria.carta, pizzeria.pedidosActivos)
            resultado
        }
    }
}
