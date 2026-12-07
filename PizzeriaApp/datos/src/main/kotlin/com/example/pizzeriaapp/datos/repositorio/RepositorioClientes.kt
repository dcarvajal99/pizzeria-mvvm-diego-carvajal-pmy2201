package com.example.pizzeriaapp.datos.repositorio

import com.example.pizzeriaapp.datos.fuente.FuenteDatosLocal
import com.example.pizzeriaapp.datos.modelo.Cliente
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.ejecutarSeguro
import com.example.pizzeriaapp.utilidades.formatearTelefono
import com.example.pizzeriaapp.utilidades.normalizarCorreo
import com.example.pizzeriaapp.utilidades.validarDatosCliente
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/** Datos que ingresa la persona para registrar un cliente. */
data class NuevoCliente(val nombre: String, val correo: String, val telefono: String, val direccion: String = "")

/** Ubicación simulada que reciben los clientes registrados desde la app (el formulario no la pide). */
const val UBICACION_PREDETERMINADA_KM: Int = 5

/** Acceso a los clientes. Los ViewModels dependen de esta interfaz, no de cómo se guardan los datos. */
interface RepositorioClientes {
    /** Clientes registrados en orden de registro; emite de nuevo con cada cambio. */
    val clientes: Flow<List<Cliente>>

    /** Valida los datos y rechaza duplicados (mismo nombre y correo). */
    suspend fun registrar(nuevo: NuevoCliente): Resultado<Cliente>
}

/** Clientes guardados en la [FuenteDatosLocal]. */
class RepositorioClientesLocal(private val fuente: FuenteDatosLocal) : RepositorioClientes {
    override val clientes: Flow<List<Cliente>> =
        fuente.datos.filterNotNull().map { it.clientes }.distinctUntilChanged()

    override suspend fun registrar(nuevo: NuevoCliente): Resultado<Cliente> {
        val errores = validarDatosCliente(nuevo.nombre, nuevo.correo, nuevo.telefono)
        if (errores.hayErrores) return Resultado.Error(errores.primero.orEmpty())
        val cliente = Cliente(
            nombre = nuevo.nombre.trim(),
            telefono = requireNotNull(formatearTelefono(nuevo.telefono)),
            correo = requireNotNull(normalizarCorreo(nuevo.correo)),
            direccion = nuevo.direccion.trim().ifEmpty { "Dirección no informada" },
            ubicacionKm = UBICACION_PREDETERMINADA_KM,
        )
        return fuente.modificar {
            ejecutarSeguro {
                val registrado = registrarCliente(cliente)
                require(registrado === cliente) { "${registrado.nombre} ya está registrado con ese correo." }
                registrado
            }
        }
    }
}
