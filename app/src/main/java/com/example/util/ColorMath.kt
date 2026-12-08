package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.model.ColorRole
import com.example.model.EditableColorScheme
import com.example.model.HarmonyType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class ContrastRating(
    val ratio: Double,
    val levelAr: String,
    val passesAA: Boolean,
    val passesAAA: Boolean
)

object ColorMath {

    fun argbToColor(argb: Long): Color = Color(argb.toInt())

    fun colorToArgbLong(color: Color): Long {
        val a = (color.alpha * 255f).roundToInt().coerceIn(0, 255)
        val r = (color.red * 255f).roundToInt().coerceIn(0, 255)
        val g = (color.green * 255f).roundToInt().coerceIn(0, 255)
        val b = (color.blue * 255f).roundToInt().coerceIn(0, 255)
        return ((a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()) and 0xFFFFFFFFL
    }

    fun rgbToArgb(r: Int, g: Int, b: Int, a: Int = 255): Long {
        val rc = r.coerceIn(0, 255).toLong()
        val gc = g.coerceIn(0, 255).toLong()
        val bc = b.coerceIn(0, 255).toLong()
        val ac = a.coerceIn(0, 255).toLong()
        return ((ac shl 24) or (rc shl 16) or (gc shl 8) or bc) and 0xFFFFFFFFL
    }

    fun argbToRgbTriple(argb: Long): Triple<Int, Int, Int> {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return Triple(r, g, b)
    }

    fun argbToHex(argb: Long): String {
        val (r, g, b) = argbToRgbTriple(argb)
        return "#%02X%02X%02X".format(r, g, b)
    }

    fun parseHexToArgb(input: String): Long? {
        val clean = input.trim().removePrefix("#").uppercase()
        return when (clean.length) {
            6 -> {
                val rgb = clean.toLongOrNull(16) ?: return null
                (0xFF000000L or rgb) and 0xFFFFFFFFL
            }
            8 -> clean.toLongOrNull(16)?.and(0xFFFFFFFFL)
            else -> null
        }
    }

    /** Returns FloatArray [hue (0..360), saturation (0..1), value (0..1)] */
    fun argbToHsv(argb: Long): FloatArray {
        val (rInt, gInt, bInt) = argbToRgbTriple(argb)
        val r = rInt / 255f
        val g = gInt / 255f
        val b = bInt / 255f
        val cMax = max(r, max(g, b))
        val cMin = min(r, min(g, b))
        val delta = cMax - cMin

        val hue = when {
            delta < 1e-5f -> 0f
            cMax == r -> 60f * (((g - b) / delta) % 6f)
            cMax == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val sat = if (cMax < 1e-5f) 0f else delta / cMax
        return floatArrayOf(hue, sat.coerceIn(0f, 1f), cMax.coerceIn(0f, 1f))
    }

    fun hsvToArgb(hue: Float, saturation: Float, value: Float): Long {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)

        val c = v * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = v - c

        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        val r = ((r1 + m) * 255f).roundToInt()
        val g = ((g1 + m) * 255f).roundToInt()
        val b = ((b1 + m) * 255f).roundToInt()
        return rgbToArgb(r, g, b)
    }

    fun relativeLuminance(argb: Long): Double {
        val (r, g, b) = argbToRgbTriple(argb)
        fun channel(c: Int): Double {
            val srgb = c / 255.0
            return if (srgb <= 0.03928) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    fun contrastRatio(fgArgb: Long, bgArgb: Long): Double {
        val l1 = relativeLuminance(fgArgb)
        val l2 = relativeLuminance(bgArgb)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun evaluateContrast(fgArgb: Long, bgArgb: Long): ContrastRating {
        val ratio = contrastRatio(fgArgb, bgArgb)
        return when {
            ratio >= 7.0 -> ContrastRating(ratio, "AAA ممتاز", passesAA = true, passesAAA = true)
            ratio >= 4.5 -> ContrastRating(ratio, "AA جيد", passesAA = true, passesAAA = false)
            ratio >= 3.0 -> ContrastRating(ratio, "AA نص كبير", passesAA = false, passesAAA = false)
            else -> ContrastRating(ratio, "تباين منخفض", passesAA = false, passesAAA = false)
        }
    }

    fun bestOnColor(bgArgb: Long): Long {
        val whiteContrast = contrastRatio(0xFFFFFFFFL, bgArgb)
        val darkInk = 0xFF0F172A
        val darkContrast = contrastRatio(darkInk, bgArgb)
        return if (whiteContrast >= darkContrast) 0xFFFFFFFFL else darkInk
    }

    fun blend(colorA: Long, colorB: Long, ratioB: Float): Long {
        val t = ratioB.coerceIn(0f, 1f)
        val (r1, g1, b1) = argbToRgbTriple(colorA)
        val (r2, g2, b2) = argbToRgbTriple(colorB)
        val r = (r1 + (r2 - r1) * t).roundToInt()
        val g = (g1 + (g2 - g1) * t).roundToInt()
        val b = (b1 + (b2 - b1) * t).roundToInt()
        return rgbToArgb(r, g, b)
    }

    fun generateSchemesFromSeed(
        seedArgb: Long,
        harmonyType: HarmonyType
    ): Pair<EditableColorScheme, EditableColorScheme> {
        val hsv = argbToHsv(seedArgb)
        val h1 = hsv[0]
        val s1 = hsv[1].coerceAtLeast(0.45f)

        val (h2, h3) = when (harmonyType) {
            HarmonyType.ANALOGOUS -> ((h1 + 32f) % 360f) to ((h1 + 328f) % 360f)
            HarmonyType.COMPLEMENTARY -> ((h1 + 180f) % 360f) to ((h1 + 150f) % 360f)
            HarmonyType.TRIADIC -> ((h1 + 120f) % 360f) to ((h1 + 240f) % 360f)
            HarmonyType.MONOCHROME -> h1 to ((h1 + 12f) % 360f)
        }

        val s2 = if (harmonyType == HarmonyType.MONOCHROME) (s1 * 0.45f) else (s1 * 0.85f).coerceIn(0.35f, 0.9f)
        val s3 = if (harmonyType == HarmonyType.MONOCHROME) (s1 * 0.65f) else (s1 * 0.82f).coerceIn(0.35f, 0.9f)

        // Light scheme
        val lightPrimary = hsvToArgb(h1, s1.coerceIn(0.5f, 0.92f), 0.72f)
        val lightOnPrimary = bestOnColor(lightPrimary)
        val lightPrimaryContainer = hsvToArgb(h1, 0.22f, 0.95f)
        val lightOnPrimaryContainer = hsvToArgb(h1, 0.85f, 0.22f)

        val lightSecondary = hsvToArgb(h2, s2, 0.68f)
        val lightOnSecondary = bestOnColor(lightSecondary)
        val lightSecondaryContainer = hsvToArgb(h2, 0.20f, 0.94f)
        val lightOnSecondaryContainer = hsvToArgb(h2, 0.80f, 0.22f)

        val lightTertiary = hsvToArgb(h3, s3, 0.70f)
        val lightOnTertiary = bestOnColor(lightTertiary)
        val lightTertiaryContainer = hsvToArgb(h3, 0.22f, 0.95f)
        val lightOnTertiaryContainer = hsvToArgb(h3, 0.80f, 0.22f)

        val lightBg = hsvToArgb(h1, 0.03f, 0.985f)
        val lightSurface = 0xFFFFFFFFL
        val lightSurfaceVariant = hsvToArgb(h1, 0.06f, 0.94f)
        val lightOnBg = hsvToArgb(h1, 0.20f, 0.12f)
        val lightOnSurfaceVariant = hsvToArgb(h1, 0.16f, 0.36f)
        val lightOutline = hsvToArgb(h1, 0.12f, 0.82f)

        val lightScheme = EditableColorScheme(
            primary = lightPrimary,
            onPrimary = lightOnPrimary,
            primaryContainer = lightPrimaryContainer,
            onPrimaryContainer = lightOnPrimaryContainer,
            secondary = lightSecondary,
            onSecondary = lightOnSecondary,
            secondaryContainer = lightSecondaryContainer,
            onSecondaryContainer = lightOnSecondaryContainer,
            tertiary = lightTertiary,
            onTertiary = lightOnTertiary,
            tertiaryContainer = lightTertiaryContainer,
            onTertiaryContainer = lightOnTertiaryContainer,
            background = lightBg,
            onBackground = lightOnBg,
            surface = lightSurface,
            onSurface = lightOnBg,
            surfaceVariant = lightSurfaceVariant,
            onSurfaceVariant = lightOnSurfaceVariant,
            outline = lightOutline,
            error = 0xFFDC2626,
            onError = 0xFFFFFFFF
        )

        val darkScheme = deriveDarkFromLight(lightScheme)
        return lightScheme to darkScheme
    }

    fun deriveDarkFromLight(light: EditableColorScheme): EditableColorScheme {
        fun brightenAccent(argb: Long, targetValue: Float = 0.88f, maxSat: Float = 0.72f): Long {
            val hsv = argbToHsv(argb)
            return hsvToArgb(hsv[0], hsv[1].coerceAtMost(maxSat), targetValue)
        }

        fun darkContainer(argb: Long): Long {
            val hsv = argbToHsv(argb)
            return hsvToArgb(hsv[0], hsv[1].coerceIn(0.45f, 0.75f), 0.32f)
        }

        fun onDarkContainer(argb: Long): Long {
            val hsv = argbToHsv(argb)
            return hsvToArgb(hsv[0], 0.22f, 0.96f)
        }

        val primaryHsv = argbToHsv(light.primary)
        val dPrimary = brightenAccent(light.primary, 0.90f, 0.70f)
        val dSecondary = brightenAccent(light.secondary, 0.88f, 0.65f)
        val dTertiary = brightenAccent(light.tertiary, 0.88f, 0.68f)

        val dBg = hsvToArgb(primaryHsv[0], 0.18f, 0.08f)
        val dSurface = hsvToArgb(primaryHsv[0], 0.16f, 0.12f)
        val dSurfaceVariant = hsvToArgb(primaryHsv[0], 0.18f, 0.18f)
        val dOutline = hsvToArgb(primaryHsv[0], 0.16f, 0.34f)
        val dOnBg = hsvToArgb(primaryHsv[0], 0.05f, 0.95f)
        val dOnSurfaceVar = hsvToArgb(primaryHsv[0], 0.08f, 0.78f)
        val dError = 0xFFF87171L

        return EditableColorScheme(
            primary = dPrimary,
            onPrimary = bestOnColor(dPrimary),
            primaryContainer = darkContainer(light.primary),
            onPrimaryContainer = onDarkContainer(light.primary),
            secondary = dSecondary,
            onSecondary = bestOnColor(dSecondary),
            secondaryContainer = darkContainer(light.secondary),
            onSecondaryContainer = onDarkContainer(light.secondary),
            tertiary = dTertiary,
            onTertiary = bestOnColor(dTertiary),
            tertiaryContainer = darkContainer(light.tertiary),
            onTertiaryContainer = onDarkContainer(light.tertiary),
            background = dBg,
            onBackground = dOnBg,
            surface = dSurface,
            onSurface = dOnBg,
            surfaceVariant = dSurfaceVariant,
            onSurfaceVariant = dOnSurfaceVar,
            outline = dOutline,
            error = dError,
            onError = bestOnColor(dError)
        )
    }

    fun deriveLightFromDark(dark: EditableColorScheme): EditableColorScheme {
        fun deepenAccent(argb: Long): Long {
            val hsv = argbToHsv(argb)
            return hsvToArgb(hsv[0], hsv[1].coerceAtLeast(0.55f), 0.70f)
        }

        fun lightContainer(argb: Long): Long {
            val hsv = argbToHsv(argb)
            return hsvToArgb(hsv[0], 0.22f, 0.95f)
        }

        fun onLightContainer(argb: Long): Long {
            val hsv = argbToHsv(argb)
            return hsvToArgb(hsv[0], 0.85f, 0.22f)
        }

        val primaryHsv = argbToHsv(dark.primary)
        val lPrimary = deepenAccent(dark.primary)
        val lSecondary = deepenAccent(dark.secondary)
        val lTertiary = deepenAccent(dark.tertiary)

        val lBg = hsvToArgb(primaryHsv[0], 0.03f, 0.985f)
        val lSurface = 0xFFFFFFFFL
        val lSurfaceVariant = hsvToArgb(primaryHsv[0], 0.06f, 0.94f)
        val lOutline = hsvToArgb(primaryHsv[0], 0.12f, 0.82f)
        val lOnBg = hsvToArgb(primaryHsv[0], 0.20f, 0.12f)
        val lOnSurfaceVar = hsvToArgb(primaryHsv[0], 0.16f, 0.36f)
        val lError = 0xFFDC2626L

        return EditableColorScheme(
            primary = lPrimary,
            onPrimary = bestOnColor(lPrimary),
            primaryContainer = lightContainer(dark.primary),
            onPrimaryContainer = onLightContainer(dark.primary),
            secondary = lSecondary,
            onSecondary = bestOnColor(lSecondary),
            secondaryContainer = lightContainer(dark.secondary),
            onSecondaryContainer = onLightContainer(dark.secondary),
            tertiary = lTertiary,
            onTertiary = bestOnColor(lTertiary),
            tertiaryContainer = lightContainer(dark.tertiary),
            onTertiaryContainer = onLightContainer(dark.tertiary),
            background = lBg,
            onBackground = lOnBg,
            surface = lSurface,
            onSurface = lOnBg,
            surfaceVariant = lSurfaceVariant,
            onSurfaceVariant = lOnSurfaceVar,
            outline = lOutline,
            error = lError,
            onError = bestOnColor(lError)
        )
    }

    fun exportAsCompose(
        light: EditableColorScheme,
        dark: EditableColorScheme,
        cornerRadiusDp: Int
    ): String = buildString {
        appendLine("// Generated by ColorStudio")
        appendLine("import androidx.compose.foundation.shape.RoundedCornerShape")
        appendLine("import androidx.compose.material3.*")
        appendLine("import androidx.compose.ui.graphics.Color")
        appendLine("import androidx.compose.ui.unit.dp")
        appendLine()
        appendLine("val CustomLightColorScheme = lightColorScheme(")
        ColorRole.entries.forEachIndexed { idx, role ->
            val comma = if (idx < ColorRole.entries.lastIndex) "," else ""
            appendLine("    ${role.tokenKey} = Color(0x${"%08X".format(light[role])})$comma")
        }
        appendLine(")")
        appendLine()
        appendLine("val CustomDarkColorScheme = darkColorScheme(")
        ColorRole.entries.forEachIndexed { idx, role ->
            val comma = if (idx < ColorRole.entries.lastIndex) "," else ""
            appendLine("    ${role.tokenKey} = Color(0x${"%08X".format(dark[role])})$comma")
        }
        appendLine(")")
        appendLine()
        appendLine("val CustomShapes = Shapes(")
        appendLine("    small = RoundedCornerShape(${(cornerRadiusDp * 0.65f).roundToInt().coerceAtLeast(4)}.dp),")
        appendLine("    medium = RoundedCornerShape($cornerRadiusDp.dp),")
        appendLine("    large = RoundedCornerShape(${(cornerRadiusDp * 1.3f).roundToInt().coerceAtLeast(8)}.dp)")
        appendLine(")")
    }

    fun exportAsJson(
        light: EditableColorScheme,
        dark: EditableColorScheme,
        cornerRadiusDp: Int
    ): String = buildString {
        appendLine("{")
        appendLine("  \"cornerRadiusDp\": $cornerRadiusDp,")
        appendLine("  \"light\": {")
        ColorRole.entries.forEachIndexed { idx, role ->
            val comma = if (idx < ColorRole.entries.lastIndex) "," else ""
            appendLine("    \"${role.tokenKey}\": \"${argbToHex(light[role])}\"$comma")
        }
        appendLine("  },")
        appendLine("  \"dark\": {")
        ColorRole.entries.forEachIndexed { idx, role ->
            val comma = if (idx < ColorRole.entries.lastIndex) "," else ""
            appendLine("    \"${role.tokenKey}\": \"${argbToHex(dark[role])}\"$comma")
        }
        appendLine("  }")
        appendLine("}")
    }

    fun exportAsCss(
        light: EditableColorScheme,
        dark: EditableColorScheme,
        cornerRadiusDp: Int
    ): String = buildString {
        appendLine(":root {")
        appendLine("  --radius-medium: ${cornerRadiusDp}px;")
        ColorRole.entries.forEach { role ->
            appendLine("  --md-sys-color-${role.tokenKey}: ${argbToHex(light[role])};")
        }
        appendLine("}")
        appendLine()
        appendLine("@media (prefers-color-scheme: dark) {")
        appendLine("  :root {")
        ColorRole.entries.forEach { role ->
            appendLine("    --md-sys-color-${role.tokenKey}: ${argbToHex(dark[role])};")
        }
        appendLine("  }")
        appendLine("}")
    }
}
