package com.example.pizzeriaapp.datos.repositorio

import com.example.pizzeriaapp.datos.fuente.EtapaCarga
import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.modelo.ResumenPizzeria
import com.example.pizzeriaapp.datos.modelo.resumirPizzeria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** Resumen de la pizzería para el inicio. */
interface RepositorioResumen {
    /** Resumen vigente; emite de nuevo con cada cliente o pedido registrado. */
    val resumen: Flow<ResumenPizzeria>

    /** Vuelve a leer los datos por etapas y avisa cada una; al terminar, [resumen] queda al día. */
    fun actualizar(): Flow<EtapaCarga>
}

/** Resumen calculado con los datos de la [FuenteDatosLocal]. */
class RepositorioResumenLocal(private val fuente: FuenteDatosLocal) : RepositorioResumen {
    override val resumen: Flow<ResumenPizzeria> =
        fuente.datos.filterNotNull().map { resumirPizzeria(it.clientes, it.pedidos) }.distinctUntilChanged()

    override fun actualizar(): Flow<EtapaCarga> = flow {
        emitAll(fuente.cargar())
        // El cálculo del resumen es inmediato: no espera la latencia de la fuente.
        emit(EtapaCarga.RESUMEN)
    }
}
