package com.example.pizzeriaapp

import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioClientes
import com.example.pizzeriaapp.datos.repositorio.RepositorioClientesLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidos
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductos
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductosLocal
import com.example.pizzeriaapp.datos.repositorio.RepositorioResumen
import com.example.pizzeriaapp.datos.repositorio.RepositorioResumenLocal
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Latencia simulada de la fuente de datos en la app, para que los indicadores de progreso se vean
 * como con una base de datos real: la carga completa toma alrededor de 1,4 segundos.
 */
val LATENCIA_SIMULADA: Duration = 450.milliseconds

/**
 * Raíz de composición (inyección de dependencias manual, sin librerías): el único lugar que sabe
 * qué implementación hay detrás de cada interfaz. Los cuatro repositorios comparten la misma fuente,
 * así un cliente registrado en una pantalla aparece en todas. Para cambiar la lista en memoria por
 * una base de datos bastaría con otra implementación aquí; ni los ViewModels ni las vistas cambian.
 */
class ContenedorDependencias(latencia: Duration = LATENCIA_SIMULADA) {
    private val fuente = FuenteDatosLocal(latencia = latencia)

    val repositorioClientes: RepositorioClientes = RepositorioClientesLocal(fuente)
    val repositorioProductos: RepositorioProductos = RepositorioProductosLocal(fuente)
    val repositorioPedidos: RepositorioPedidos = RepositorioPedidosLocal(fuente)
    val repositorioResumen: RepositorioResumen = RepositorioResumenLocal(fuente)
}
