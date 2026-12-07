package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.ui.consulta.ConsultaViewModel
import com.example.pizzeriaapp.ui.inicio.MainViewModel
import com.example.pizzeriaapp.ui.principal.PantallaPrincipal
import com.example.pizzeriaapp.ui.registro.RegistroViewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

/**
 * Crea un ViewModel por pantalla principal y le entrega, por el constructor, los repositorios que
 * necesita. viewModels() conserva cada ViewModel, y con él su estado, aunque la pantalla rote.
 */
class MainActivity : ComponentActivity() {
    private val contenedor: ContenedorDependencias get() = (application as PizzeriaApplication).contenedor

    private val mainViewModel: MainViewModel by viewModels {
        fabrica { MainViewModel(contenedor.repositorioResumen, contenedor.repositorioPedidos) }
    }
    private val registroViewModel: RegistroViewModel by viewModels {
        fabrica { RegistroViewModel(contenedor.repositorioClientes, contenedor.repositorioProductos, contenedor.repositorioPedidos) }
    }
    private val consultaViewModel: ConsultaViewModel by viewModels {
        fabrica { ConsultaViewModel(contenedor.repositorioProductos) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                PantallaPrincipal(mainViewModel, registroViewModel, consultaViewModel)
            }
        }
    }
}

/** Fábrica de un ViewModel con dependencias en el constructor. */
private inline fun <reified VM : ViewModel> fabrica(crossinline crear: () -> VM): ViewModelProvider.Factory =
    viewModelFactory { initializer { crear() } }
