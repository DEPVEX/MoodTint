package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BuiltInPresets
import com.example.model.ColorRole
import com.example.model.CustomThemeConfig
import com.example.model.EditableColorScheme
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_studio_prefs")

class ThemeRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LIGHT_SCHEME_JSON = stringPreferencesKey("light_scheme_json")
        val DARK_SCHEME_JSON = stringPreferencesKey("dark_scheme_json")
        val CORNER_RADIUS_DP = intPreferencesKey("corner_radius_dp")
        val ACTIVE_PRESET_ID = stringPreferencesKey("active_preset_id")
        val CUSTOM_PRESETS_JSON = stringPreferencesKey("custom_presets_json")
    }

    val themeConfigFlow: Flow<CustomThemeConfig> = context.themeDataStore.data.map { prefs ->
        val defaultPreset = BuiltInPresets.electricIndigo
        val mode = ThemeMode.fromKey(prefs[Keys.THEME_MODE])
        val light = prefs[Keys.LIGHT_SCHEME_JSON]
            ?.let { decodeScheme(it, defaultPreset.lightScheme) }
            ?: defaultPreset.lightScheme
        val dark = prefs[Keys.DARK_SCHEME_JSON]
            ?.let { decodeScheme(it, defaultPreset.darkScheme) }
            ?: defaultPreset.darkScheme
        val cornerRadius = prefs[Keys.CORNER_RADIUS_DP] ?: defaultPreset.cornerRadiusDp
        val activePresetId = prefs[Keys.ACTIVE_PRESET_ID]
        val customPresets = prefs[Keys.CUSTOM_PRESETS_JSON]
            ?.let { decodePresets(it) }
            ?: emptyList()

        CustomThemeConfig(
            themeMode = mode,
            lightScheme = light,
            darkScheme = dark,
            cornerRadiusDp = cornerRadius.coerceIn(0, 28),
            activePresetId = activePresetId ?: if (prefs[Keys.LIGHT_SCHEME_JSON] == null) defaultPreset.id else null,
            customPresets = customPresets
        )
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
        }
    }

    suspend fun saveSchemes(
        light: EditableColorScheme,
        dark: EditableColorScheme,
        activePresetId: String?
    ) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.LIGHT_SCHEME_JSON] = encodeScheme(light).toString()
            prefs[Keys.DARK_SCHEME_JSON] = encodeScheme(dark).toString()
            if (activePresetId != null) {
                prefs[Keys.ACTIVE_PRESET_ID] = activePresetId
            } else {
                prefs.remove(Keys.ACTIVE_PRESET_ID)
            }
        }
    }

    suspend fun saveCornerRadius(dp: Int) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.CORNER_RADIUS_DP] = dp.coerceIn(0, 28)
        }
    }

    suspend fun applyPreset(preset: ThemePreset) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.LIGHT_SCHEME_JSON] = encodeScheme(preset.lightScheme).toString()
            prefs[Keys.DARK_SCHEME_JSON] = encodeScheme(preset.darkScheme).toString()
            prefs[Keys.CORNER_RADIUS_DP] = preset.cornerRadiusDp
            prefs[Keys.ACTIVE_PRESET_ID] = preset.id
        }
    }

    suspend fun saveCustomPresets(presets: List<ThemePreset>, activeId: String? = null) {
        context.themeDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_PRESETS_JSON] = encodePresets(presets)
            if (activeId != null) {
                prefs[Keys.ACTIVE_PRESET_ID] = activeId
            }
        }
    }

    private fun encodeScheme(scheme: EditableColorScheme): JSONObject {
        val obj = JSONObject()
        ColorRole.entries.forEach { role ->
            obj.put(role.tokenKey, scheme[role])
        }
        return obj
    }

    private fun decodeScheme(jsonStr: String, fallback: EditableColorScheme): EditableColorScheme {
        return try {
            val obj = JSONObject(jsonStr)
            var current = fallback
            ColorRole.entries.forEach { role ->
                if (obj.has(role.tokenKey)) {
                    current = current.withRole(role, obj.getLong(role.tokenKey) and 0xFFFFFFFFL)
                }
            }
            current
        } catch (_: Exception) {
            fallback
        }
    }

    private fun encodePresets(presets: List<ThemePreset>): String {
        val array = JSONArray()
        presets.forEach { preset ->
            val obj = JSONObject().apply {
                put("id", preset.id)
                put("nameAr", preset.nameAr)
                put("subtitleAr", preset.subtitleAr)
                put("cornerRadiusDp", preset.cornerRadiusDp)
                put("lightScheme", encodeScheme(preset.lightScheme))
                put("darkScheme", encodeScheme(preset.darkScheme))
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodePresets(jsonStr: String): List<ThemePreset> {
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<ThemePreset>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val light = decodeScheme(
                    obj.getJSONObject("lightScheme").toString(),
                    BuiltInPresets.electricIndigo.lightScheme
                )
                val dark = decodeScheme(
                    obj.getJSONObject("darkScheme").toString(),
                    BuiltInPresets.electricIndigo.darkScheme
                )
                list.add(
                    ThemePreset(
                        id = obj.getString("id"),
                        nameAr = obj.getString("nameAr"),
                        subtitleAr = obj.optString("subtitleAr", "ثيم مخصص محفوظ"),
                        lightScheme = light,
                        darkScheme = dark,
                        cornerRadiusDp = obj.optInt("cornerRadiusDp", 18),
                        isBuiltIn = false
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }
}
