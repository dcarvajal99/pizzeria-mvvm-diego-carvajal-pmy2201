import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo de datos: Cliente, Producto, Pedido, cálculo de costos, inventario y repositorio. Kotlin puro, sin Android.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
}

dependencies {
    // api: quien use :datos también ve Resultado, validaciones y CoroutineDispatcher de su API pública.
    api(project(":utilidades"))
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
