package com.example.pizzeriaapp

import androidx.test.core.app.ApplicationProvider
import org.junit.rules.ExternalResource

/**
 * Los datos viven en la Application (el contenedor de dependencias), que es la misma en todas las
 * pruebas. Esta regla los vuelve a los de ejemplo antes de abrir la actividad de cada prueba.
 */
class ReglaDatosDeEjemplo : ExternalResource() {
    override fun before() {
        ApplicationProvider.getApplicationContext<PizzeriaApplication>().reiniciarDatos()
    }
}
