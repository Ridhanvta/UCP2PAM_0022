package com.example.ternakku.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import com.example.ternakku.R

@Composable
private fun lightTernakColorScheme() = lightColorScheme(
    primary = colorResource(R.color.primary_green),
    onPrimary = colorResource(R.color.on_primary_white),
    primaryContainer = colorResource(R.color.primary_container_green),
    onPrimaryContainer = colorResource(R.color.on_primary_container_dark),
    secondary = colorResource(R.color.secondary_amber),
    onSecondary = colorResource(R.color.on_secondary_white),
    secondaryContainer = colorResource(R.color.secondary_container_warm),
    onSecondaryContainer = colorResource(R.color.on_secondary_container_dark),
    tertiary = colorResource(R.color.accent_coral),
    background = colorResource(R.color.background_light),
    onBackground = colorResource(R.color.text_primary_dark),
    surface = colorResource(R.color.surface_white),
    onSurface = colorResource(R.color.text_primary_dark),
    surfaceVariant = colorResource(R.color.surface_variant_soft),
    onSurfaceVariant = colorResource(R.color.text_secondary_muted),
    outline = colorResource(R.color.outline_border),
    error = colorResource(R.color.error_red),
    onError = colorResource(R.color.on_error_white),
    errorContainer = colorResource(R.color.error_container_soft),
    onErrorContainer = colorResource(R.color.on_error_container_dark)
)

@Composable
private fun darkTernakColorScheme() = darkColorScheme(
    primary = colorResource(R.color.dark_primary),
    onPrimary = colorResource(R.color.dark_on_primary),
    primaryContainer = colorResource(R.color.dark_primary_container),
    onPrimaryContainer = colorResource(R.color.dark_on_primary_container),
    secondary = colorResource(R.color.dark_secondary),
    onSecondary = colorResource(R.color.dark_on_secondary),
    secondaryContainer = colorResource(R.color.dark_secondary_container),
    onSecondaryContainer = colorResource(R.color.dark_on_secondary_container),
    tertiary = colorResource(R.color.dark_secondary),
    background = colorResource(R.color.dark_background),
    onBackground = colorResource(R.color.dark_on_surface),
    surface = colorResource(R.color.dark_surface),
    onSurface = colorResource(R.color.dark_on_surface),
    surfaceVariant = colorResource(R.color.dark_surface_variant),
    onSurfaceVariant = colorResource(R.color.dark_on_surface_variant),
    outline = colorResource(R.color.dark_outline),
    error = colorResource(R.color.dark_error),
    onError = colorResource(R.color.dark_on_error),
    errorContainer = colorResource(R.color.dark_error_container),
    onErrorContainer = colorResource(R.color.dark_on_error_container)
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkTernakColorScheme()
        else -> lightTernakColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ternakTypography(),
        content = content
    )
}
