package com.example.pizzeriaapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Tomate80,
    primaryContainer = TomateContenedorOscuro,
    onPrimaryContainer = TomateSobreContenedorOscuro,
    secondary = Albahaca80,
    secondaryContainer = AlbahacaContenedorOscuro,
    onSecondaryContainer = AlbahacaSobreContenedorOscuro,
    tertiary = Queso80,
    tertiaryContainer = QuesoContenedorOscuro,
    onTertiaryContainer = QuesoSobreContenedorOscuro,
    background = FondoOscuro,
    surface = FondoOscuro,
    surfaceVariant = SuperficieVarianteOscura,
    onSurfaceVariant = SobreSuperficieVarianteOscura,
    surfaceContainerLow = SuperficieContenedorBajaOscura,
    surfaceContainer = SuperficieContenedorOscura,
    surfaceContainerHigh = SuperficieContenedorAltaOscura,
    surfaceContainerHighest = SuperficieContenedorMasAltaOscura,
)

private val LightColorScheme = lightColorScheme(
    primary = Tomate40,
    primaryContainer = TomateContenedorClaro,
    onPrimaryContainer = TomateSobreContenedorClaro,
    secondary = Albahaca40,
    secondaryContainer = AlbahacaContenedorClaro,
    onSecondaryContainer = AlbahacaSobreContenedorClaro,
    tertiary = Queso40,
    tertiaryContainer = QuesoContenedorClaro,
    onTertiaryContainer = QuesoSobreContenedorClaro,
    background = FondoClaro,
    surface = FondoClaro,
    surfaceVariant = SuperficieVarianteClara,
    onSurfaceVariant = SobreSuperficieVarianteClara,
    surfaceContainerLow = SuperficieContenedorBajaClara,
    surfaceContainer = SuperficieContenedorClara,
    surfaceContainerHigh = SuperficieContenedorAltaClara,
    surfaceContainerHighest = SuperficieContenedorMasAltaClara,
)

@Composable
fun PizzeriaAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+. Se desactiva para usar los colores de la pizzería.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}