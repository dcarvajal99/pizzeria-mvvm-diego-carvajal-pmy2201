package com.example.pizzeriaapp.ui.registro

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.datos.modelo.Pedido
import com.example.pizzeriaapp.datos.modelo.Producto
import com.example.pizzeriaapp.datos.repositorio.NuevoCliente
import com.example.pizzeriaapp.datos.repositorio.RepositorioClientes
import com.example.pizzeriaapp.datos.repositorio.RepositorioPedidos
import com.example.pizzeriaapp.datos.repositorio.RepositorioProductos
import com.example.pizzeriaapp.ui.comun.GeneradorAvisos
import com.example.pizzeriaapp.ui.comun.Mensaje
import com.example.pizzeriaapp.ui.comun.Progreso
import com.example.pizzeriaapp.utilidades.ErroresCliente
import com.example.pizzeriaapp.utilidades.RANGO_CANTIDAD
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.validarDatosCliente
import kotlinx.coroutines.launch

const val TITULO_REGISTRAR_CLIENTE: String = "Registrando cliente..."
const val TITULO_REGISTRAR_PEDIDO: String = "Registrando pedido..."

enum class CampoCliente { NOMBRE, CORREO, TELEFONO, DIRECCION }

/** Lo escrito en el formulario de cliente y el error de cada campo. */
data class FormularioCliente(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val errores: ErroresCliente = ErroresCliente(),
)

/** Lo elegido en el formulario de pedido: posiciones en las listas de clientes y de la carta. */
data class FormularioPedido(val indiceCliente: Int = -1, val indiceProducto: Int = 0, val cantidad: Int = 1)

/** Lo que dibujan las pantallas de clientes y de pedidos. */
data class EstadoRegistro(
    val clientes: List<Cliente> = emptyList(),
    val carta: List<Producto> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val formularioCliente: FormularioCliente = FormularioCliente(),
    val formularioPedido: FormularioPedido = FormularioPedido(),
    val progreso: Progreso? = null,
    val mensaje: Mensaje? = null,
    /** Aumenta con cada cliente registrado; la vista lo usa para cerrar el teclado. */
    val clientesRegistrados: Int = 0,
) {
    val ocupado: Boolean get() = progreso != null
    val clienteElegido: Cliente? get() = clientes.getOrNull(formularioPedido.indiceCliente)
    val productoElegido: Producto? get() = carta.getOrNull(formularioPedido.indiceProducto)
    val puedeRegistrarPedido: Boolean get() = !ocupado && clienteElegido != null && productoElegido != null
    val puedeRestarCantidad: Boolean get() = formularioPedido.cantidad > RANGO_CANTIDAD.first
    val puedeSumarCantidad: Boolean get() = formularioPedido.cantidad < RANGO_CANTIDAD.last
}

/** Lo que la persona puede hacer en los formularios. La vista depende de esta interfaz, no del ViewModel. */
interface AccionesRegistro {
    fun cambiarCampo(campo: CampoCliente, valor: String)
    fun registrarCliente()
    fun elegirCliente(indice: Int)
    fun elegirProducto(indice: Int)
    fun cambiarCantidad(diferencia: Int)
    fun registrarPedido()

    /** La vista avisa que ya mostró el mensaje [id], para no repetirlo al rotar la pantalla. */
    fun mensajeMostrado(id: Long)
}

/**
 * ViewModel de los formularios de registro de clientes y de pedidos, y de sus listados.
 * Guarda lo que la persona escribe y elige, muestra los errores de validación bajo cada campo y
 * pide los registros a los repositorios. Las reglas (formato del correo y del celular, duplicados,
 * rango de cantidad, número de pedido) son del modelo: el ViewModel solo presenta su resultado.
 */
class RegistroViewModel(
    private val repositorioClientes: RepositorioClientes,
    repositorioProductos: RepositorioProductos,
    private val repositorioPedidos: RepositorioPedidos,
) : ViewModel(), AccionesRegistro {
    private val estadoMutable = MutableLiveData(EstadoRegistro())
    val estado: LiveData<EstadoRegistro> = estadoMutable
    private val avisos = GeneradorAvisos()

    init {
        viewModelScope.launch {
            repositorioClientes.clientes.collect { clientes ->
                publicar {
                    // Si cambió la cantidad de clientes, el pedido parte con el último registrado.
                    val pedido = if (clientes.size != this.clientes.size) formularioPedido.copy(indiceCliente = clientes.lastIndex) else formularioPedido
                    copy(clientes = clientes, formularioPedido = pedido)
                }
            }
        }
        viewModelScope.launch { repositorioProductos.productos.collect { carta -> publicar { copy(carta = carta) } } }
        viewModelScope.launch { repositorioPedidos.pedidos.collect { pedidos -> publicar { copy(pedidos = pedidos) } } }
    }

    override fun cambiarCampo(campo: CampoCliente, valor: String) = publicar {
        val f = formularioCliente
        // Al corregir un campo, su error desaparece.
        copy(
            formularioCliente = when (campo) {
                CampoCliente.NOMBRE -> f.copy(nombre = valor, errores = f.errores.copy(nombre = null))
                CampoCliente.CORREO -> f.copy(correo = valor, errores = f.errores.copy(correo = null))
                CampoCliente.TELEFONO -> f.copy(telefono = valor, errores = f.errores.copy(telefono = null))
                CampoCliente.DIRECCION -> f.copy(direccion = valor)
            },
        )
    }

    override fun registrarCliente() {
        val actual = estadoActual()
        if (actual.ocupado) return
        val f = actual.formularioCliente
        // La regla de validación es del modelo (utilidades); aquí solo se ubica cada error bajo su campo.
        val errores = validarDatosCliente(f.nombre, f.correo, f.telefono)
        if (errores.hayErrores) {
            publicar { copy(formularioCliente = f.copy(errores = errores)) }
            return
        }
        ejecutar(TITULO_REGISTRAR_CLIENTE) {
            when (val resultado = repositorioClientes.registrar(NuevoCliente(f.nombre, f.correo, f.telefono, f.direccion))) {
                is Resultado.Exito -> publicar {
                    copy(
                        formularioCliente = FormularioCliente(),
                        clientesRegistrados = clientesRegistrados + 1,
                        mensaje = avisos.exito("Cliente ${resultado.valor.nombre} registrado."),
                    )
                }
                is Resultado.Error -> publicar { copy(mensaje = avisos.error(resultado.mensaje)) }
            }
        }
    }

    override fun elegirCliente(indice: Int) = publicar { copy(formularioPedido = formularioPedido.copy(indiceCliente = indice)) }

    override fun elegirProducto(indice: Int) = publicar { copy(formularioPedido = formularioPedido.copy(indiceProducto = indice)) }

    override fun cambiarCantidad(diferencia: Int) = publicar {
        copy(formularioPedido = formularioPedido.copy(cantidad = (formularioPedido.cantidad + diferencia).coerceIn(RANGO_CANTIDAD)))
    }

    override fun registrarPedido() {
        val actual = estadoActual()
        if (!actual.puedeRegistrarPedido) return
        val cliente = actual.clienteElegido ?: return
        val producto = actual.productoElegido ?: return
        ejecutar(TITULO_REGISTRAR_PEDIDO) {
            when (val resultado = repositorioPedidos.registrar(cliente, producto, actual.formularioPedido.cantidad)) {
                is Resultado.Exito -> publicar {
                    copy(
                        formularioPedido = formularioPedido.copy(cantidad = 1),
                        mensaje = avisos.exito("Pedido #${resultado.valor.id} registrado para ${resultado.valor.cliente.nombre}."),
                    )
                }
                is Resultado.Error -> publicar { copy(mensaje = avisos.error(resultado.mensaje)) }
            }
        }
    }

    override fun mensajeMostrado(id: Long) {
        if (estadoActual().mensaje?.id == id) publicar { copy(mensaje = null) }
    }

    /** Muestra el progreso mientras corre [operacion] y lo quita al terminar, salga bien o mal. */
    private fun ejecutar(titulo: String, operacion: suspend () -> Unit) {
        publicar { copy(progreso = Progreso(titulo), mensaje = null) }
        viewModelScope.launch {
            try {
                operacion()
            } finally {
                publicar { copy(progreso = null) }
            }
        }
    }

    private inline fun publicar(cambio: EstadoRegistro.() -> EstadoRegistro) {
        estadoMutable.value = estadoActual().cambio()
    }

    private fun estadoActual(): EstadoRegistro = estadoMutable.value ?: EstadoRegistro()
}
