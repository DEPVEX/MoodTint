package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.BuiltInPresets
import com.example.model.CustomThemeConfig
import com.example.model.EditableColorScheme
import com.example.model.ThemeMode
import com.example.util.ColorMath
import kotlin.math.roundToInt

fun EditableColorScheme.toMaterialColorScheme(isDark: Boolean): ColorScheme {
    val primaryCol = ColorMath.argbToColor(primary)
    val onPrimaryCol = ColorMath.argbToColor(onPrimary)
    val primaryContCol = ColorMath.argbToColor(primaryContainer)
    val onPrimaryContCol = ColorMath.argbToColor(onPrimaryContainer)

    val secondaryCol = ColorMath.argbToColor(secondary)
    val onSecondaryCol = ColorMath.argbToColor(onSecondary)
    val secondaryContCol = ColorMath.argbToColor(secondaryContainer)
    val onSecondaryContCol = ColorMath.argbToColor(onSecondaryContainer)

    val tertiaryCol = ColorMath.argbToColor(tertiary)
    val onTertiaryCol = ColorMath.argbToColor(onTertiary)
    val tertiaryContCol = ColorMath.argbToColor(tertiaryContainer)
    val onTertiaryContCol = ColorMath.argbToColor(onTertiaryContainer)

    val bgCol = ColorMath.argbToColor(background)
    val onBgCol = ColorMath.argbToColor(onBackground)
    val surfaceCol = ColorMath.argbToColor(surface)
    val onSurfaceCol = ColorMath.argbToColor(onSurface)
    val surfaceVarCol = ColorMath.argbToColor(surfaceVariant)
    val onSurfaceVarCol = ColorMath.argbToColor(onSurfaceVariant)
    val outlineCol = ColorMath.argbToColor(outline)
    val outlineVarCol = ColorMath.argbToColor(ColorMath.blend(outline, surface, 0.45f))

    val errorCol = ColorMath.argbToColor(error)
    val onErrorCol = ColorMath.argbToColor(onError)
    val errorContArgb = if (isDark) ColorMath.blend(error, surface, 0.72f) else ColorMath.blend(error, 0xFFFFFFFFL, 0.85f)
    val errorContCol = ColorMath.argbToColor(errorContArgb)
    val onErrorContCol = ColorMath.argbToColor(ColorMath.bestOnColor(errorContArgb))

    val surfLowest = ColorMath.argbToColor(
        if (isDark) ColorMath.blend(surface, 0xFF000000L, 0.25f) else 0xFFFFFFFFL
    )
    val surfLow = ColorMath.argbToColor(ColorMath.blend(surface, surfaceVariant, 0.35f))
    val surfMid = ColorMath.argbToColor(ColorMath.blend(surface, surfaceVariant, 0.65f))
    val surfHigh = ColorMath.argbToColor(ColorMath.blend(surface, surfaceVariant, 0.88f))
    val surfHighest = surfaceVarCol

    return if (isDark) {
        darkColorScheme(
            primary = primaryCol,
            onPrimary = onPrimaryCol,
            primaryContainer = primaryContCol,
            onPrimaryContainer = onPrimaryContCol,
            secondary = secondaryCol,
            onSecondary = onSecondaryCol,
            secondaryContainer = secondaryContCol,
            onSecondaryContainer = onSecondaryContCol,
            tertiary = tertiaryCol,
            onTertiary = onTertiaryCol,
            tertiaryContainer = tertiaryContCol,
            onTertiaryContainer = onTertiaryContCol,
            background = bgCol,
            onBackground = onBgCol,
            surface = surfaceCol,
            onSurface = onSurfaceCol,
            surfaceVariant = surfaceVarCol,
            onSurfaceVariant = onSurfaceVarCol,
            outline = outlineCol,
            outlineVariant = outlineVarCol,
            error = errorCol,
            onError = onErrorCol,
            errorContainer = errorContCol,
            onErrorContainer = onErrorContCol,
            surfaceContainerLowest = surfLowest,
            surfaceContainerLow = surfLow,
            surfaceContainer = surfMid,
            surfaceContainerHigh = surfHigh,
            surfaceContainerHighest = surfHighest
        )
    } else {
        lightColorScheme(
            primary = primaryCol,
            onPrimary = onPrimaryCol,
            primaryContainer = primaryContCol,
            onPrimaryContainer = onPrimaryContCol,
            secondary = secondaryCol,
            onSecondary = onSecondaryCol,
            secondaryContainer = secondaryContCol,
            onSecondaryContainer = onSecondaryContCol,
            tertiary = tertiaryCol,
            onTertiary = onTertiaryCol,
            tertiaryContainer = tertiaryContCol,
            onTertiaryContainer = onTertiaryContCol,
            background = bgCol,
            onBackground = onBgCol,
            surface = surfaceCol,
            onSurface = onSurfaceCol,
            surfaceVariant = surfaceVarCol,
            onSurfaceVariant = onSurfaceVarCol,
            outline = outlineCol,
            outlineVariant = outlineVarCol,
            error = errorCol,
            onError = onErrorCol,
            errorContainer = errorContCol,
            onErrorContainer = onErrorContCol,
            surfaceContainerLowest = surfLowest,
            surfaceContainerLow = surfLow,
            surfaceContainer = surfMid,
            surfaceContainerHigh = surfHigh,
            surfaceContainerHighest = surfHighest
        )
    }
}

fun buildCustomShapes(cornerRadiusDp: Int): Shapes {
    val medium = cornerRadiusDp.coerceIn(0, 28)
    val small = (medium * 0.65f).roundToInt().coerceAtLeast(4)
    val large = (medium * 1.3f).roundToInt().coerceAtLeast(8)
    val extraSmall = (medium * 0.4f).roundToInt().coerceAtLeast(2)
    val extraLarge = (medium * 1.55f).roundToInt().coerceAtLeast(12)
    return Shapes(
        extraSmall = RoundedCornerShape(extraSmall.dp),
        small = RoundedCornerShape(small.dp),
        medium = RoundedCornerShape(medium.dp),
        large = RoundedCornerShape(large.dp),
        extraLarge = RoundedCornerShape(extraLarge.dp)
    )
}

@Composable
fun ColorStudioTheme(
    config: CustomThemeConfig = CustomThemeConfig(),
    overrideDarkPreview: Boolean? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = overrideDarkPreview ?: when (config.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val activeScheme = if (useDark) config.darkScheme else config.lightScheme
    val colorScheme = activeScheme.toMaterialColorScheme(isDark = useDark)
    val shapes = buildCustomShapes(config.cornerRadiusDp)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                val bgLuminance = ColorMath.relativeLuminance(activeScheme.background)
                val lightIconsNeeded = bgLuminance < 0.45
                controller.isAppearanceLightStatusBars = !lightIconsNeeded
                controller.isAppearanceLightNavigationBars = !lightIconsNeeded
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StudioTypography,
        shapes = shapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val preset = BuiltInPresets.electricIndigo
    ColorStudioTheme(
        config = CustomThemeConfig(
            themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT,
            lightScheme = preset.lightScheme,
            darkScheme = preset.darkScheme,
            cornerRadiusDp = preset.cornerRadiusDp
        ),
        content = content
    )
}
