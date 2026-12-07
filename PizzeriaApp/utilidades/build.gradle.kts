import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo de utilidades: validaciones, formato y manejo de errores reutilizables. Kotlin puro, sin Android.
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
    testImplementation(libs.junit)
}
