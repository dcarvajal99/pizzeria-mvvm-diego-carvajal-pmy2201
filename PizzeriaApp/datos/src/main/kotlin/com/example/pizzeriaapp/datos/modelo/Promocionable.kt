package com.example.pizzeriaapp.datos.modelo

/** Marca las clases de productos (pizzas o combos) que califican para promociones especiales. */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class Promocionable(val porcentaje: Int, val motivo: String)

/**
 * Lee @Promocionable desde la clase real del producto en tiempo de ejecución.
 * Ajuste para Android: usa la reflection de Java, incluida en la plataforma, en lugar de
 * kotlin-reflect (findAnnotation), que sumaría una biblioteca de varios MB a la app.
 */
fun Producto.promocion(): Promocionable? = javaClass.getAnnotation(Promocionable::class.java)
