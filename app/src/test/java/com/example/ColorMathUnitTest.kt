package com.example

import com.example.model.BuiltInPresets
import com.example.model.HarmonyType
import com.example.util.ColorMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMathUnitTest {

    @Test
    fun `hex parse and format round trip`() {
        val argb = ColorMath.parseHexToArgb("#4F46E5")
        assertEquals(0xFF4F46E5L, argb)
        assertEquals("#4F46E5", ColorMath.argbToHex(argb!!))
    }

    @Test
    fun `hsv round trip preserves color`() {
        val original = 0xFFE11D48L
        val hsv = ColorMath.argbToHsv(original)
        val restored = ColorMath.hsvToArgb(hsv[0], hsv[1], hsv[2])
        assertEquals("#E11D48", ColorMath.argbToHex(restored))
    }

    @Test
    fun `contrast ratio black and white is 21`() {
        val ratio = ColorMath.contrastRatio(0xFFFFFFFFL, 0xFF000000L)
        assertEquals(21.0, ratio, 0.05)
    }

    @Test
    fun `bestOnColor selects readable contrast`() {
        assertEquals(0xFFFFFFFFL, ColorMath.bestOnColor(0xFF1E1B4BL))
        assertEquals(0xFF0F172AL, ColorMath.bestOnColor(0xFFFEF3C7L))
    }

    @Test
    fun `harmony generator produces passing AA primary contrast in light and dark`() {
        val (light, dark) = ColorMath.generateSchemesFromSeed(0xFF4F46E5L, HarmonyType.TRIADIC)
        val lightRating = ColorMath.evaluateContrast(light.onPrimary, light.primary)
        val darkRating = ColorMath.evaluateContrast(dark.onPrimary, dark.primary)
        assertTrue(lightRating.passesAA)
        assertTrue(darkRating.passesAA)
    }

    @Test
    fun `export formats contain custom tokens`() {
        val preset = BuiltInPresets.electricIndigo
        val composeCode = ColorMath.exportAsCompose(preset.lightScheme, preset.darkScheme, 18)
        val jsonCode = ColorMath.exportAsJson(preset.lightScheme, preset.darkScheme, 18)
        val cssCode = ColorMath.exportAsCss(preset.lightScheme, preset.darkScheme, 18)

        assertTrue(composeCode.contains("CustomLightColorScheme"))
        assertTrue(composeCode.contains("CustomDarkColorScheme"))
        assertTrue(jsonCode.contains("\"cornerRadiusDp\": 18"))
        assertTrue(cssCode.contains("--md-sys-color-primary: #4F46E5"))
    }
}
