package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ThemeRepository
import com.example.model.BuiltInPresets
import com.example.model.ColorRole
import com.example.model.ColorRoleGroup
import com.example.model.CustomThemeConfig
import com.example.model.EditableColorScheme
import com.example.model.ExportFormat
import com.example.model.HarmonyType
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.util.ColorMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ThemeStudioUiState(
    val config: CustomThemeConfig = CustomThemeConfig(),
    val editingDarkPalette: Boolean = false,
    val selectedGroup: ColorRoleGroup? = null,
    val activeEditorRole: ColorRole? = null,
    val selectedHarmony: HarmonyType = HarmonyType.ANALOGOUS,
    val exportFormat: ExportFormat = ExportFormat.COMPOSE,
    val isSaveDialogOpen: Boolean = false,
    val statusBannerAr: String? = null
) {
    val editingScheme: EditableColorScheme
        get() = if (editingDarkPalette) config.darkScheme else config.lightScheme
}

class ThemeStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ThemeRepository(application.applicationContext)

    private val _localUi = MutableStateFlow(LocalUiControls())

    private data class LocalUiControls(
        val editingDarkPalette: Boolean? = null,
        val selectedGroup: ColorRoleGroup? = null,
        val activeEditorRole: ColorRole? = null,
        val selectedHarmony: HarmonyType = HarmonyType.ANALOGOUS,
        val exportFormat: ExportFormat = ExportFormat.COMPOSE,
        val isSaveDialogOpen: Boolean = false,
        val statusBannerAr: String? = null
    )

    val uiState: StateFlow<ThemeStudioUiState> = combine(
        repository.themeConfigFlow,
        _localUi
    ) { config, local ->
        val defaultEditingDark = when (config.themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> false
        }
        ThemeStudioUiState(
            config = config,
            editingDarkPalette = local.editingDarkPalette ?: defaultEditingDark,
            selectedGroup = local.selectedGroup,
            activeEditorRole = local.activeEditorRole,
            selectedHarmony = local.selectedHarmony,
            exportFormat = local.exportFormat,
            isSaveDialogOpen = local.isSaveDialogOpen,
            statusBannerAr = local.statusBannerAr
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ThemeStudioUiState()
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.saveThemeMode(mode)
            val editDark = when (mode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> null
            }
            _localUi.update { it.copy(editingDarkPalette = editDark) }
        }
    }

    fun setEditingDarkPalette(isDark: Boolean) {
        _localUi.update { it.copy(editingDarkPalette = isDark) }
        viewModelScope.launch {
            // Also switch live theme mode so the user immediately sees the palette they are editing!
            repository.saveThemeMode(if (isDark) ThemeMode.DARK else ThemeMode.LIGHT)
        }
    }

    fun selectGroupFilter(group: ColorRoleGroup?) {
        _localUi.update { it.copy(selectedGroup = group) }
    }

    fun openColorEditor(role: ColorRole) {
        _localUi.update { it.copy(activeEditorRole = role) }
    }

    fun closeColorEditor() {
        _localUi.update { it.copy(activeEditorRole = null) }
    }

    fun updateRoleColor(role: ColorRole, argb: Long, autoFixPairedContrast: Boolean = false) {
        val state = uiState.value
        val currentConfig = state.config
        var updatedTarget = (if (state.editingDarkPalette) currentConfig.darkScheme else currentConfig.lightScheme)
            .withRole(role, argb)

        if (autoFixPairedContrast) {
            val paired = role.pairedRoleToken?.let { ColorRole.fromTokenKey(it) }
            if (paired != null && paired.tokenKey.startsWith("on")) {
                updatedTarget = updatedTarget.withRole(paired, ColorMath.bestOnColor(argb))
            }
        }

        val newLight = if (state.editingDarkPalette) currentConfig.lightScheme else updatedTarget
        val newDark = if (state.editingDarkPalette) updatedTarget else currentConfig.darkScheme

        viewModelScope.launch {
            repository.saveSchemes(newLight, newDark, activePresetId = null)
        }
    }

    fun autoFixContrastForRole(role: ColorRole) {
        val state = uiState.value
        val scheme = state.editingScheme
        val pairedKey = role.pairedRoleToken ?: return
        val pairedRole = ColorRole.fromTokenKey(pairedKey) ?: return

        val isForegroundRole = role.tokenKey.startsWith("on")
        val updatedColor = if (isForegroundRole) {
            ColorMath.bestOnColor(scheme[pairedRole])
        } else {
            // Fix the paired 'on' role against this background role
            val bestOn = ColorMath.bestOnColor(scheme[role])
            updateRoleColor(pairedRole, bestOn)
            return
        }
        updateRoleColor(role, updatedColor)
    }

    fun setHarmonyType(harmonyType: HarmonyType) {
        _localUi.update { it.copy(selectedHarmony = harmonyType) }
    }

    fun generateFromSeed(seedArgb: Long) {
        val harmony = uiState.value.selectedHarmony
        val (light, dark) = ColorMath.generateSchemesFromSeed(seedArgb, harmony)
        viewModelScope.launch {
            repository.saveSchemes(light, dark, activePresetId = null)
            showStatus("تم توليد لوحة نهار وليل متناغمة (${harmony.labelAr})")
        }
    }

    fun syncOppositePalette() {
        val state = uiState.value
        val currentConfig = state.config
        val (newLight, newDark, msg) = if (state.editingDarkPalette) {
            val derivedLight = ColorMath.deriveLightFromDark(currentConfig.darkScheme)
            Triple(derivedLight, currentConfig.darkScheme, "تم اشتقاق لوحة النهار من لوحة الليل")
        } else {
            val derivedDark = ColorMath.deriveDarkFromLight(currentConfig.lightScheme)
            Triple(currentConfig.lightScheme, derivedDark, "تم توليد الوضع الداكن تلقائياً من ألوانك")
        }
        viewModelScope.launch {
            repository.saveSchemes(newLight, newDark, activePresetId = null)
            showStatus(msg)
        }
    }

    fun updateCornerRadius(dp: Int) {
        viewModelScope.launch {
            repository.saveCornerRadius(dp)
        }
    }

    fun applyPreset(preset: ThemePreset) {
        viewModelScope.launch {
            repository.applyPreset(preset)
            showStatus("تم تطبيق ثيم: ${preset.nameAr}")
        }
    }

    fun resetToDefault() {
        applyPreset(BuiltInPresets.electricIndigo)
    }

    fun openSavePresetDialog() {
        _localUi.update { it.copy(isSaveDialogOpen = true) }
    }

    fun closeSavePresetDialog() {
        _localUi.update { it.copy(isSaveDialogOpen = false) }
    }

    fun saveCurrentAsPreset(nameAr: String) {
        val trimmed = nameAr.trim()
        if (trimmed.isEmpty()) return
        val currentConfig = uiState.value.config
        val newPreset = ThemePreset(
            id = "custom_${UUID.randomUUID()}",
            nameAr = trimmed,
            subtitleAr = "ثيم مخصص • حواف ${currentConfig.cornerRadiusDp}dp",
            lightScheme = currentConfig.lightScheme,
            darkScheme = currentConfig.darkScheme,
            cornerRadiusDp = currentConfig.cornerRadiusDp,
            isBuiltIn = false
        )
        val updatedList = listOf(newPreset) + currentConfig.customPresets
        viewModelScope.launch {
            repository.saveCustomPresets(updatedList, activeId = newPreset.id)
            _localUi.update { it.copy(isSaveDialogOpen = false) }
            showStatus("تم حفظ الثيم \"$trimmed\"")
        }
    }

    fun deleteCustomPreset(presetId: String) {
        val currentConfig = uiState.value.config
        val updatedList = currentConfig.customPresets.filterNot { it.id == presetId }
        viewModelScope.launch {
            repository.saveCustomPresets(updatedList)
            showStatus("تم حذف الثيم المحفوظ")
        }
    }

    fun setExportFormat(format: ExportFormat) {
        _localUi.update { it.copy(exportFormat = format) }
    }

    fun showMessage(message: String) {
        showStatus(message)
    }

    fun clearStatus() {
        _localUi.update { it.copy(statusBannerAr = null) }
    }

    private fun showStatus(message: String) {
        _localUi.update { it.copy(statusBannerAr = message) }
    }
}
