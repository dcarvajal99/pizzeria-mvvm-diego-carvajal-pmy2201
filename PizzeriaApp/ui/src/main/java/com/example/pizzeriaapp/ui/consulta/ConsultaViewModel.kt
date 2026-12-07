package com.example.pizzeriaapp.ui.consulta

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.modelo.Categoria
import com.example.pizzeriaapp.datos.modelo.Producto
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductos
import kotlinx.coroutines.launch

/** Productos de una categoría, en el orden de la carta. */
data class GrupoProductos(val categoria: Categoria, val productos: List<Producto>)

/** Lo que dibuja la consulta de productos. [filtro] null significa todas las categorías. */
data class EstadoConsulta(
    val categorias: List<Categoria> = emptyList(),
    val filtro: Categoria? = null,
    val grupos: List<GrupoProductos> = emptyList(),
    val totalCarta: Int = 0,
) {
    val totalMostrados: Int get() = grupos.sumOf { it.productos.size }
}

/** Lo que la persona puede hacer en la consulta. La vista depende de esta interfaz, no del ViewModel. */
interface AccionesConsulta {
    fun filtrar(categoria: Categoria?)
}

/**
 * ViewModel de la consulta de productos: observa la carta y la entrega agrupada por categoría,
 * con un filtro opcional. Agrupar y filtrar es lógica de presentación: la carta y sus precios
 * siguen siendo del modelo.
 */
class ConsultaViewModel(repositorioProductos: RepositorioProductos) : ViewModel(), AccionesConsulta {
    private val estadoMutable = MutableLiveData(EstadoConsulta())
    val estado: LiveData<EstadoConsulta> = estadoMutable
    private var carta: List<Producto> = emptyList()

    init {
        viewModelScope.launch {
            repositorioProductos.productos.collect { productos ->
                carta = productos
                publicarConFiltro(estadoActual().filtro)
            }
        }
    }

    override fun filtrar(categoria: Categoria?) = publicarConFiltro(categoria)

    private fun publicarConFiltro(filtro: Categoria?) {
        val visibles = carta.filter { filtro == null || it.categoria == filtro }
        estadoMutable.value = EstadoConsulta(
            categorias = carta.map { it.categoria }.distinct(),
            filtro = filtro,
            grupos = visibles.groupBy { it.categoria }.map { (categoria, productos) -> GrupoProductos(categoria, productos) },
            totalCarta = carta.size,
        )
    }

    private fun estadoActual(): EstadoConsulta = estadoMutable.value ?: EstadoConsulta()
}
