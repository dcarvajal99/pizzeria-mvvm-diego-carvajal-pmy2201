package com.example.pizzeriaapp

import android.app.Application
import androidx.annotation.VisibleForTesting

/** Guarda el contenedor de dependencias mientras la app está abierta: los datos sobreviven a una rotación. */
class PizzeriaApplication : Application() {
    lateinit var contenedor: ContenedorDependencias
        private set

    override fun onCreate() {
        super.onCreate()
        contenedor = ContenedorDependencias()
    }

    /** Las pruebas instrumentadas parten cada una con los datos de ejemplo. */
    @VisibleForTesting
    fun reiniciarDatos() {
        contenedor = ContenedorDependencias()
    }
}
