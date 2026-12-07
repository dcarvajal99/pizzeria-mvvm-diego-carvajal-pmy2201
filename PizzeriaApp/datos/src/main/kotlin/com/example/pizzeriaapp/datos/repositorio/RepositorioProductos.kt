package com.example.pizzeriaapp.datos.repositorio

import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.modelo.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/** Acceso a la carta. La app solo la consulta. */
interface RepositorioProductos {
    /** Productos de la carta; emite de nuevo si la carta cambia. */
    val productos: Flow<List<Producto>>
}

/** Carta guardada en la [FuenteDatosLocal]. */
class RepositorioProductosLocal(fuente: FuenteDatosLocal) : RepositorioProductos {
    override val productos: Flow<List<Producto>> =
        fuente.datos.filterNotNull().map { it.carta }.distinctUntilChanged()
}
