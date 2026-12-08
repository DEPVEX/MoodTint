package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ColorRole
import com.example.model.ColorRoleGroup
import com.example.model.HarmonyType
import com.example.model.ThemeMode
import com.example.util.ColorMath
import com.example.viewmodel.ThemeStudioUiState
import kotlin.math.roundToInt

private val seedSwatches = listOf(
    0xFF4F46E5L,
    0xFF0EA5E9L,
    0xFF059669L,
    0xFFE11D48L,
    0xFFD97706L,
    0xFF9333EAL,
    0xFF0F766EL,
    0xFF2563EBL
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    uiState: ThemeStudioUiState,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectEditingPalette: (Boolean) -> Unit,
    onSyncOppositeMode: () -> Unit,
    onSelectHarmony: (HarmonyType) -> Unit,
    onGenerateFromSeed: (Long) -> Unit,
    onCornerRadiusChanged: (Int) -> Unit,
    onSelectGroupFilter: (ColorRoleGroup?) -> Unit,
    onEditRole: (ColorRole) -> Unit,
    onResetTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeScheme = uiState.editingScheme
    val visibleGroups = if (uiState.selectedGroup != null) {
        listOf(uiState.selectedGroup)
    } else {
        ColorRoleGroup.entries
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.studio_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.studio_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onResetTheme,
                    modifier = Modifier.testTag("reset_theme_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.reset_theme),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Theme Mode & Dark/Light Palette Editor Selector
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "وضع العرض (Theme Mode)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = uiState.config.themeMode == mode
                            val icon = when (mode) {
                                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                ThemeMode.DARK -> Icons.Rounded.DarkMode
                            }
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onSelectThemeMode(mode) }
                                    .testTag("theme_mode_${mode.key}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = mode.labelAr,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Independent Light vs Dark Palette Editor Toggle + Auto-Sync
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PaletteSwitchPill(
                            label = stringResource(R.string.palette_editing_light),
                            selected = !uiState.editingDarkPalette,
                            onClick = { onSelectEditingPalette(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_light_palette_button")
                        )
                        PaletteSwitchPill(
                            label = stringResource(R.string.palette_editing_dark),
                            selected = uiState.editingDarkPalette,
                            onClick = { onSelectEditingPalette(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_dark_palette_button")
                        )
                    }

                    OutlinedButton(
                        onClick = onSyncOppositeMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sync_opposite_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.editingDarkPalette) {
                                "اشتقاق لوحة النهار من ألوان الليل"
                            } else {
                                "توليد الوضع الداكن تلقائياً من ألوان النهار"
                            }
                        )
                    }
                }
            }
        }

        // Hero Live Palette & Harmony Card
        item {
            val heroGradient = Brush.linearGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
                )
            )
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        MaterialTheme.shapes.large
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(heroGradient)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.seed_harmony_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        // Signature 4-color live dot cluster
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                activeScheme.primary,
                                activeScheme.secondary,
                                activeScheme.tertiary,
                                activeScheme.surfaceVariant
                            ).forEach { argb ->
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(ColorMath.argbToColor(argb))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                )
                            }
                        }
                    }

                    // Harmony Type Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HarmonyType.entries) { harmony ->
                            FilterChip(
                                selected = uiState.selectedHarmony == harmony,
                                onClick = { onSelectHarmony(harmony) },
                                label = { Text(harmony.labelAr) }
                            )
                        }
                    }

                    // Seed Swatches Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        seedSwatches.forEach { seed ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ColorMath.argbToColor(seed))
                                    .border(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.surface,
                                        CircleShape
                                    )
                                    .clickable { onGenerateFromSeed(seed) }
                                    .testTag("seed_swatch_${ColorMath.argbToHex(seed)}")
                            )
                        }
                    }

                    // Corner Radius Live Control
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RoundedCorner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.corner_radius_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "${uiState.config.cornerRadiusDp} dp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Slider(
                            value = uiState.config.cornerRadiusDp.toFloat(),
                            onValueChange = { onCornerRadiusChanged(it.roundToInt()) },
                            valueRange = 0f..28f,
                            modifier = Modifier.testTag("corner_radius_slider")
                        )
                    }
                }
            }
        }

        // Group Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedGroup == null,
                        onClick = { onSelectGroupFilter(null) },
                        label = { Text("جميع الألوان (${ColorRole.entries.size})") }
                    )
                }
                items(ColorRoleGroup.entries) { group ->
                    FilterChip(
                        selected = uiState.selectedGroup == group,
                        onClick = {
                            onSelectGroupFilter(if (uiState.selectedGroup == group) null else group)
                        },
                        label = { Text(group.labelAr) }
                    )
                }
            }
        }

        // Categorized Full Color Role Controls
        visibleGroups.forEach { group ->
            val roles = ColorRole.entries.filter { it.group == group }
            item(key = "header_${group.name}") {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = group.labelAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = group.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(roles, key = { it.tokenKey }) { role ->
                val roleArgb = activeScheme[role]
                val pairedRole = role.pairedRoleToken?.let { ColorRole.fromTokenKey(it) }
                val contrast = pairedRole?.let {
                    val bg = if (role.tokenKey.startsWith("on")) activeScheme[it] else roleArgb
                    val fg = if (role.tokenKey.startsWith("on")) roleArgb else activeScheme[it]
                    ColorMath.evaluateContrast(fg, bg)
                }
                ColorRoleRowCard(
                    role = role,
                    argb = roleArgb,
                    contrastLabel = contrast?.let { "${"%.1f".format(it.ratio)}:1" },
                    contrastPasses = contrast?.passesAA ?: true,
                    onClick = { onEditRole(role) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PaletteSwitchPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = spring(),
        label = "palette_pill_bg"
    )
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        modifier = modifier
            .height(48.dp)
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.secondary else Color.Transparent,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ColorRoleRowCard(
    role: ColorRole,
    argb: Long,
    contrastLabel: String?,
    contrastPasses: Boolean,
    onClick: () -> Unit
) {
    val swatchColor by animateColorAsState(
        targetValue = ColorMath.argbToColor(argb),
        animationSpec = spring(),
        label = "swatch_${role.tokenKey}"
    )

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                MaterialTheme.shapes.medium
            )
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("color_role_${role.tokenKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(swatchColor)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        MaterialTheme.shapes.small
                    )
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = role.labelAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "${role.tokenKey} • ${ColorMath.argbToHex(argb)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (contrastLabel != null) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (contrastPasses) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = contrastLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (contrastPasses) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "تعديل ${role.labelAr}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
