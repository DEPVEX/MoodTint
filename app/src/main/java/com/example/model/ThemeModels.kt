package com.example.model

enum class ThemeMode(val key: String, val labelAr: String) {
    SYSTEM("system", "تلقائي"),
    LIGHT("light", "فاتح"),
    DARK("dark", "داكن");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.find { it.key == key } ?: SYSTEM
    }
}

enum class ColorRoleGroup(val labelAr: String, val subtitleAr: String) {
    PRIMARY("الألوان الأساسية", "العناصر الرئيسية والأزرار البارزة"),
    SECONDARY("الألوان الثانوية", "الأزرار المساندة والشارات"),
    TERTIARY("الألوان الثلاثية", "التمييز والتفاصيل الإضافية"),
    SURFACES("الخلفيات والأسطح", "البطاقات والنصوص والحدود"),
    SEMANTIC("ألوان التنبيه", "حالات الخطأ والتحذير")
}

enum class ColorRole(
    val tokenKey: String,
    val labelAr: String,
    val group: ColorRoleGroup,
    val pairedRoleToken: String? = null
) {
    PRIMARY("primary", "الأساسي", ColorRoleGroup.PRIMARY, "onPrimary"),
    ON_PRIMARY("onPrimary", "النص على الأساسي", ColorRoleGroup.PRIMARY, "primary"),
    PRIMARY_CONTAINER("primaryContainer", "حاوية الأساسي", ColorRoleGroup.PRIMARY, "onPrimaryContainer"),
    ON_PRIMARY_CONTAINER("onPrimaryContainer", "النص على حاوية الأساسي", ColorRoleGroup.PRIMARY, "primaryContainer"),

    SECONDARY("secondary", "الثانوي", ColorRoleGroup.SECONDARY, "onSecondary"),
    ON_SECONDARY("onSecondary", "النص على الثانوي", ColorRoleGroup.SECONDARY, "secondary"),
    SECONDARY_CONTAINER("secondaryContainer", "حاوية الثانوي", ColorRoleGroup.SECONDARY, "onSecondaryContainer"),
    ON_SECONDARY_CONTAINER("onSecondaryContainer", "النص على حاوية الثانوي", ColorRoleGroup.SECONDARY, "secondaryContainer"),

    TERTIARY("tertiary", "الثلاثي", ColorRoleGroup.TERTIARY, "onTertiary"),
    ON_TERTIARY("onTertiary", "النص على الثلاثي", ColorRoleGroup.TERTIARY, "tertiary"),
    TERTIARY_CONTAINER("tertiaryContainer", "حاوية الثلاثي", ColorRoleGroup.TERTIARY, "onTertiaryContainer"),
    ON_TERTIARY_CONTAINER("onTertiaryContainer", "النص على حاوية الثلاثي", ColorRoleGroup.TERTIARY, "tertiaryContainer"),

    BACKGROUND("background", "الخلفية", ColorRoleGroup.SURFACES, "onBackground"),
    ON_BACKGROUND("onBackground", "النص على الخلفية", ColorRoleGroup.SURFACES, "background"),
    SURFACE("surface", "السطح", ColorRoleGroup.SURFACES, "onSurface"),
    ON_SURFACE("onSurface", "النص على السطح", ColorRoleGroup.SURFACES, "surface"),
    SURFACE_VARIANT("surfaceVariant", "السطح البديل", ColorRoleGroup.SURFACES, "onSurfaceVariant"),
    ON_SURFACE_VARIANT("onSurfaceVariant", "النص على السطح البديل", ColorRoleGroup.SURFACES, "surfaceVariant"),
    OUTLINE("outline", "الحدود", ColorRoleGroup.SURFACES, "surface"),

    ERROR("error", "الخطأ", ColorRoleGroup.SEMANTIC, "onError"),
    ON_ERROR("onError", "النص على الخطأ", ColorRoleGroup.SEMANTIC, "error");

    companion object {
        fun fromTokenKey(key: String): ColorRole? = entries.find { it.tokenKey == key }
    }
}

enum class HarmonyType(val labelAr: String) {
    ANALOGOUS("متجاور"),
    COMPLEMENTARY("متكامل"),
    TRIADIC("ثلاثي"),
    MONOCHROME("أحادي")
}

enum class ExportFormat(val labelAr: String) {
    COMPOSE("Compose"),
    JSON("JSON"),
    CSS("CSS")
}

data class EditableColorScheme(
    val primary: Long,
    val onPrimary: Long,
    val primaryContainer: Long,
    val onPrimaryContainer: Long,
    val secondary: Long,
    val onSecondary: Long,
    val secondaryContainer: Long,
    val onSecondaryContainer: Long,
    val tertiary: Long,
    val onTertiary: Long,
    val tertiaryContainer: Long,
    val onTertiaryContainer: Long,
    val background: Long,
    val onBackground: Long,
    val surface: Long,
    val onSurface: Long,
    val surfaceVariant: Long,
    val onSurfaceVariant: Long,
    val outline: Long,
    val error: Long,
    val onError: Long
) {
    operator fun get(role: ColorRole): Long = when (role) {
        ColorRole.PRIMARY -> primary
        ColorRole.ON_PRIMARY -> onPrimary
        ColorRole.PRIMARY_CONTAINER -> primaryContainer
        ColorRole.ON_PRIMARY_CONTAINER -> onPrimaryContainer
        ColorRole.SECONDARY -> secondary
        ColorRole.ON_SECONDARY -> onSecondary
        ColorRole.SECONDARY_CONTAINER -> secondaryContainer
        ColorRole.ON_SECONDARY_CONTAINER -> onSecondaryContainer
        ColorRole.TERTIARY -> tertiary
        ColorRole.ON_TERTIARY -> onTertiary
        ColorRole.TERTIARY_CONTAINER -> tertiaryContainer
        ColorRole.ON_TERTIARY_CONTAINER -> onTertiaryContainer
        ColorRole.BACKGROUND -> background
        ColorRole.ON_BACKGROUND -> onBackground
        ColorRole.SURFACE -> surface
        ColorRole.ON_SURFACE -> onSurface
        ColorRole.SURFACE_VARIANT -> surfaceVariant
        ColorRole.ON_SURFACE_VARIANT -> onSurfaceVariant
        ColorRole.OUTLINE -> outline
        ColorRole.ERROR -> error
        ColorRole.ON_ERROR -> onError
    }

    fun withRole(role: ColorRole, argb: Long): EditableColorScheme = when (role) {
        ColorRole.PRIMARY -> copy(primary = argb)
        ColorRole.ON_PRIMARY -> copy(onPrimary = argb)
        ColorRole.PRIMARY_CONTAINER -> copy(primaryContainer = argb)
        ColorRole.ON_PRIMARY_CONTAINER -> copy(onPrimaryContainer = argb)
        ColorRole.SECONDARY -> copy(secondary = argb)
        ColorRole.ON_SECONDARY -> copy(onSecondary = argb)
        ColorRole.SECONDARY_CONTAINER -> copy(secondaryContainer = argb)
        ColorRole.ON_SECONDARY_CONTAINER -> copy(onSecondaryContainer = argb)
        ColorRole.TERTIARY -> copy(tertiary = argb)
        ColorRole.ON_TERTIARY -> copy(onTertiary = argb)
        ColorRole.TERTIARY_CONTAINER -> copy(tertiaryContainer = argb)
        ColorRole.ON_TERTIARY_CONTAINER -> copy(onTertiaryContainer = argb)
        ColorRole.BACKGROUND -> copy(background = argb)
        ColorRole.ON_BACKGROUND -> copy(onBackground = argb)
        ColorRole.SURFACE -> copy(surface = argb)
        ColorRole.ON_SURFACE -> copy(onSurface = argb)
        ColorRole.SURFACE_VARIANT -> copy(surfaceVariant = argb)
        ColorRole.ON_SURFACE_VARIANT -> copy(onSurfaceVariant = argb)
        ColorRole.OUTLINE -> copy(outline = argb)
        ColorRole.ERROR -> copy(error = argb)
        ColorRole.ON_ERROR -> copy(onError = argb)
    }

    fun toMap(): Map<String, Long> = ColorRole.entries.associate { it.tokenKey to this[it] }
}

data class ThemePreset(
    val id: String,
    val nameAr: String,
    val subtitleAr: String,
    val lightScheme: EditableColorScheme,
    val darkScheme: EditableColorScheme,
    val cornerRadiusDp: Int = 18,
    val isBuiltIn: Boolean = true
)

data class CustomThemeConfig(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lightScheme: EditableColorScheme = BuiltInPresets.electricIndigo.lightScheme,
    val darkScheme: EditableColorScheme = BuiltInPresets.electricIndigo.darkScheme,
    val cornerRadiusDp: Int = 18,
    val activePresetId: String? = BuiltInPresets.electricIndigo.id,
    val customPresets: List<ThemePreset> = emptyList()
)

object BuiltInPresets {
    val electricIndigo = ThemePreset(
        id = "preset_electric_indigo",
        nameAr = "نيلي كهربائي",
        subtitleAr = "تباين استوديو حديث ونقي",
        cornerRadiusDp = 18,
        lightScheme = EditableColorScheme(
            primary = 0xFF4F46E5,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFE0E7FF,
            onPrimaryContainer = 0xFF1E1B4B,
            secondary = 0xFF0EA5E9,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFE0F2FE,
            onSecondaryContainer = 0xFF0C4A6E,
            tertiary = 0xFFF43F5E,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFFFE4E6,
            onTertiaryContainer = 0xFF881337,
            background = 0xFFF8FAFC,
            onBackground = 0xFF0F172A,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF0F172A,
            surfaceVariant = 0xFFF1F5F9,
            onSurfaceVariant = 0xFF475569,
            outline = 0xFFCBD5E1,
            error = 0xFFDC2626,
            onError = 0xFFFFFFFF
        ),
        darkScheme = EditableColorScheme(
            primary = 0xFF818CF8,
            onPrimary = 0xFF1E1B4B,
            primaryContainer = 0xFF312E81,
            onPrimaryContainer = 0xFFE0E7FF,
            secondary = 0xFF38BDF8,
            onSecondary = 0xFF082F49,
            secondaryContainer = 0xFF0C4A6E,
            onSecondaryContainer = 0xFFE0F2FE,
            tertiary = 0xFFFB7185,
            onTertiary = 0xFF4C0519,
            tertiaryContainer = 0xFF881337,
            onTertiaryContainer = 0xFFFFE4E6,
            background = 0xFF0B0F19,
            onBackground = 0xFFF1F5F9,
            surface = 0xFF111827,
            onSurface = 0xFFF8FAFC,
            surfaceVariant = 0xFF1E293B,
            onSurfaceVariant = 0xFFCBD5E1,
            outline = 0xFF334155,
            error = 0xFFF87171,
            onError = 0xFF450A0A
        )
    )

    val warmEmerald = ThemePreset(
        id = "preset_warm_emerald",
        nameAr = "زمردي دافئ",
        subtitleAr = "طبيعة هادئة مع لمسة كهرمان",
        cornerRadiusDp = 22,
        lightScheme = EditableColorScheme(
            primary = 0xFF059669,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFD1FAE5,
            onPrimaryContainer = 0xFF064E3B,
            secondary = 0xFFD97706,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFFEF3C7,
            onSecondaryContainer = 0xFF78350F,
            tertiary = 0xFF0D9488,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFCCFBF1,
            onTertiaryContainer = 0xFF134E4A,
            background = 0xFFFAF9F5,
            onBackground = 0xFF1C1917,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF1C1917,
            surfaceVariant = 0xFFF2EFE9,
            onSurfaceVariant = 0xFF57534E,
            outline = 0xFFD6D3CD,
            error = 0xFFB91C1C,
            onError = 0xFFFFFFFF
        ),
        darkScheme = EditableColorScheme(
            primary = 0xFF34D399,
            onPrimary = 0xFF022C22,
            primaryContainer = 0xFF065F46,
            onPrimaryContainer = 0xFFD1FAE5,
            secondary = 0xFFFBBF24,
            onSecondary = 0xFF451A03,
            secondaryContainer = 0xFF78350F,
            onSecondaryContainer = 0xFFFEF3C7,
            tertiary = 0xFF2DD4BF,
            onTertiary = 0xFF042F2E,
            tertiaryContainer = 0xFF115E59,
            onTertiaryContainer = 0xFFCCFBF1,
            background = 0xFF0F1412,
            onBackground = 0xFFF5F5F4,
            surface = 0xFF161D1A,
            onSurface = 0xFFF5F5F4,
            surfaceVariant = 0xFF222B27,
            onSurfaceVariant = 0xFFD6D3D1,
            outline = 0xFF37433E,
            error = 0xFFF87171,
            onError = 0xFF450A0A
        )
    )

    val sunsetCoral = ThemePreset(
        id = "preset_sunset_coral",
        nameAr = "مرجاني غروب",
        subtitleAr = "طاقة دافئة وتدرجات وردية",
        cornerRadiusDp = 24,
        lightScheme = EditableColorScheme(
            primary = 0xFFE11D48,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFFFE4E6,
            onPrimaryContainer = 0xFF881337,
            secondary = 0xFFEA580C,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFFFEDD5,
            onSecondaryContainer = 0xFF7C2D12,
            tertiary = 0xFF9333EA,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFF3E8FF,
            onTertiaryContainer = 0xFF581C87,
            background = 0xFFFFF8F7,
            onBackground = 0xFF271519,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF271519,
            surfaceVariant = 0xFFFCECEB,
            onSurfaceVariant = 0xFF6B4C52,
            outline = 0xFFE8CFD3,
            error = 0xFFDC2626,
            onError = 0xFFFFFFFF
        ),
        darkScheme = EditableColorScheme(
            primary = 0xFFFB7185,
            onPrimary = 0xFF4C0519,
            primaryContainer = 0xFF9F1239,
            onPrimaryContainer = 0xFFFFE4E6,
            secondary = 0xFFFB923C,
            onSecondary = 0xFF431407,
            secondaryContainer = 0xFF9A3412,
            onSecondaryContainer = 0xFFFFEDD5,
            tertiary = 0xFFC084FC,
            onTertiary = 0xFF3B0764,
            tertiaryContainer = 0xFF6B21A8,
            onTertiaryContainer = 0xFFF3E8FF,
            background = 0xFF160D10,
            onBackground = 0xFFFDF2F4,
            surface = 0xFF201318,
            onSurface = 0xFFFDF2F4,
            surfaceVariant = 0xFF301E25,
            onSurfaceVariant = 0xFFE5C9D0,
            outline = 0xFF4B3039,
            error = 0xFFFCA5A5,
            onError = 0xFF450A0A
        )
    )

    val obsidianGold = ThemePreset(
        id = "preset_obsidian_gold",
        nameAr = "ذهبي ملكي",
        subtitleAr = "فخامة داكنة بلمعان ذهبي",
        cornerRadiusDp = 12,
        lightScheme = EditableColorScheme(
            primary = 0xFFB45309,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFFEF3C7,
            onPrimaryContainer = 0xFF451A03,
            secondary = 0xFF4B5563,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFE5E7EB,
            onSecondaryContainer = 0xFF111827,
            tertiary = 0xFF0F766E,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFCCFBF1,
            onTertiaryContainer = 0xFF134E4A,
            background = 0xFFFAF8F5,
            onBackground = 0xFF18181B,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF18181B,
            surfaceVariant = 0xFFF4F1EA,
            onSurfaceVariant = 0xFF52525B,
            outline = 0xFFD4D0C5,
            error = 0xFFB91C1C,
            onError = 0xFFFFFFFF
        ),
        darkScheme = EditableColorScheme(
            primary = 0xFFF59E0B,
            onPrimary = 0xFF291800,
            primaryContainer = 0xFF78350F,
            onPrimaryContainer = 0xFFFEF3C7,
            secondary = 0xFFA1A1AA,
            onSecondary = 0xFF18181B,
            secondaryContainer = 0xFF27272A,
            onSecondaryContainer = 0xFFF4F4F5,
            tertiary = 0xFF2DD4BF,
            onTertiary = 0xFF042F2E,
            tertiaryContainer = 0xFF115E59,
            onTertiaryContainer = 0xFFCCFBF1,
            background = 0xFF09090B,
            onBackground = 0xFFFAFAFA,
            surface = 0xFF141417,
            onSurface = 0xFFFAFAFA,
            surfaceVariant = 0xFF202025,
            onSurfaceVariant = 0xFFD4D4D8,
            outline = 0xFF3F3F46,
            error = 0xFFF87171,
            onError = 0xFF450A0A
        )
    )

    val nordicFrost = ThemePreset(
        id = "preset_nordic_frost",
        nameAr = "جليد سماوي",
        subtitleAr = "زرقة باردة ووضوح هندسي",
        cornerRadiusDp = 16,
        lightScheme = EditableColorScheme(
            primary = 0xFF0284C7,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFE0F2FE,
            onPrimaryContainer = 0xFF0C4A6E,
            secondary = 0xFF6366F1,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFE0E7FF,
            onSecondaryContainer = 0xFF312E81,
            tertiary = 0xFF14B8A6,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFCCFBF1,
            onTertiaryContainer = 0xFF134E4A,
            background = 0xFFF4F9FC,
            onBackground = 0xFF0B1924,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF0B1924,
            surfaceVariant = 0xFFE6F0F6,
            onSurfaceVariant = 0xFF3F5B6D,
            outline = 0xFFC2D6E3,
            error = 0xFFDC2626,
            onError = 0xFFFFFFFF
        ),
        darkScheme = EditableColorScheme(
            primary = 0xFF38BDF8,
            onPrimary = 0xFF082F49,
            primaryContainer = 0xFF075985,
            onPrimaryContainer = 0xFFE0F2FE,
            secondary = 0xFF818CF8,
            onSecondary = 0xFF1E1B4B,
            secondaryContainer = 0xFF3730A3,
            onSecondaryContainer = 0xFFE0E7FF,
            tertiary = 0xFF2DD4BF,
            onTertiary = 0xFF042F2E,
            tertiaryContainer = 0xFF0F766E,
            onTertiaryContainer = 0xFFCCFBF1,
            background = 0xFF07111A,
            onBackground = 0xFFF0F9FF,
            surface = 0xFF0D1B27,
            onSurface = 0xFFF0F9FF,
            surfaceVariant = 0xFF162939,
            onSurfaceVariant = 0xFFBAE6FD,
            outline = 0xFF284359,
            error = 0xFFF87171,
            onError = 0xFF450A0A
        )
    )

    val all = listOf(electricIndigo, warmEmerald, sunsetCoral, obsidianGold, nordicFrost)
}
