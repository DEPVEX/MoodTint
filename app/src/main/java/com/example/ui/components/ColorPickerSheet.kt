package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ColorRole
import com.example.model.EditableColorScheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.ColorMath
import kotlin.math.roundToInt

private val quickSwatches = listOf(
    0xFF4F46E5L, 0xFF7C3AEDL, 0xFFEC4899L, 0xFFE11D48L,
    0xFFF97316L, 0xFFF59E0BL, 0xFF10B981L, 0xFF0D9488L,
    0xFF0284C7L, 0xFF0F172AL, 0xFFF8FAFC, 0xFFFFFFFFL
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColorPickerSheet(
    role: ColorRole,
    currentScheme: EditableColorScheme,
    onColorChanged: (argb: Long, autoFixOnColor: Boolean) -> Unit,
    onAutoFixContrast: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialArgb = currentScheme[role]
    val initialHsv = remember(role) { ColorMath.argbToHsv(initialArgb) }

    var hue by remember(role) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(role) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(role) { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember(role) { mutableStateOf(ColorMath.argbToHex(initialArgb)) }
    var hexError by remember(role) { mutableStateOf(false) }
    var autoFixOnColor by remember(role) { mutableStateOf(!role.tokenKey.startsWith("on")) }

    val currentArgb = remember(hue, saturation, value) {
        ColorMath.hsvToArgb(hue, saturation, value)
    }

    LaunchedEffect(initialArgb) {
        if (initialArgb != currentArgb) {
            val hsv = ColorMath.argbToHsv(initialArgb)
            hue = hsv[0]
            saturation = hsv[1]
            value = hsv[2]
            hexInput = ColorMath.argbToHex(initialArgb)
        }
    }

    val clipboard = LocalClipboardManager.current
    val pairedRole = role.pairedRoleToken?.let { ColorRole.fromTokenKey(it) }
    val contrastRating = pairedRole?.let {
        val bg = if (role.tokenKey.startsWith("on")) currentScheme[it] else currentArgb
        val fg = if (role.tokenKey.startsWith("on")) currentArgb else currentScheme[it]
        ColorMath.evaluateContrast(fg, bg)
    }

    fun emitHsv(newH: Float, newS: Float, newV: Float) {
        hue = newH.coerceIn(0f, 360f)
        saturation = newS.coerceIn(0f, 1f)
        value = newV.coerceIn(0f, 1f)
        val argb = ColorMath.hsvToArgb(hue, saturation, value)
        hexInput = ColorMath.argbToHex(argb)
        hexError = false
        onColorChanged(argb, autoFixOnColor)
    }

    fun emitArgb(argb: Long) {
        val hsv = ColorMath.argbToHsv(argb)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
        hexInput = ColorMath.argbToHex(argb)
        hexError = false
        onColorChanged(argb, autoFixOnColor)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with live swatch & contrast status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(ColorMath.argbToColor(currentArgb))
                            .border(
                                1.5.dp,
                                MaterialTheme.colorScheme.outline,
                                MaterialTheme.shapes.medium
                            )
                    )
                    Column {
                        Text(
                            text = role.labelAr,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${role.tokenKey} • ${ColorMath.argbToHex(currentArgb)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_color_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق محرر اللون"
                    )
                }
            }

            // Contrast audit pill if paired
            if (contrastRating != null && pairedRole != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (contrastRating.passesAA) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "التباين مع ${pairedRole.labelAr}: ${"%.2f".format(contrastRating.ratio)}:1",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (contrastRating.passesAA) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                            Text(
                                text = contrastRating.levelAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (contrastRating.passesAA) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }
                        if (!contrastRating.passesAA) {
                            FilledTonalButton(
                                onClick = onAutoFixContrast,
                                modifier = Modifier.testTag("fix_contrast_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoFixHigh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تحسين")
                            }
                        }
                    }
                }
            }

            // 2D Saturation-Value Canvas (LTR coordinate space for predictable gradient)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                        .testTag("hsv_saturation_value_canvas")
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(hue) {
                                detectTapGestures { offset ->
                                    val newS = (offset.x / size.width).coerceIn(0f, 1f)
                                    val newV = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                                    emitHsv(hue, newS, newV)
                                }
                            }
                            .pointerInput(hue) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val newS = (change.position.x / size.width).coerceIn(0f, 1f)
                                    val newV = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                    emitHsv(hue, newS, newV)
                                }
                            }
                    ) {
                        val pureHue = ColorMath.argbToColor(ColorMath.hsvToArgb(hue, 1f, 1f))
                        drawRect(
                            brush = Brush.horizontalGradient(listOf(Color.White, pureHue))
                        )
                        drawRect(
                            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
                        )
                        val cx = saturation * size.width
                        val cy = (1f - value) * size.height
                        drawCircle(
                            color = Color.White,
                            radius = 12.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            radius = 14.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }

                // Hue Spectrum Slider
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "HUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${hue.roundToInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .testTag("hue_spectrum_bar")
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val newH = ((offset.x / size.width) * 360f).coerceIn(0f, 360f)
                                    emitHsv(newH, saturation, value)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val newH = ((change.position.x / size.width) * 360f).coerceIn(0f, 360f)
                                    emitHsv(newH, saturation, value)
                                }
                            }
                    ) {
                        val hueColors = listOf(
                            Color(0xFFFF0000),
                            Color(0xFFFFFF00),
                            Color(0xFF00FF00),
                            Color(0xFF00FFFF),
                            Color(0xFF0000FF),
                            Color(0xFFFF00FF),
                            Color(0xFFFF0000)
                        )
                        drawRoundRect(
                            brush = Brush.horizontalGradient(hueColors),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                        val thumbX = (hue / 360f) * size.width
                        drawCircle(
                            color = Color.White,
                            radius = (size.height / 2f) - 2.dp.toPx(),
                            center = Offset(thumbX.coerceIn(14.dp.toPx(), size.width - 14.dp.toPx()), size.height / 2f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            }

            // RGB Fine-Tune Sliders
            val (r, g, b) = ColorMath.argbToRgbTriple(currentArgb)
            RgbSliderRow(
                label = "R",
                value = r,
                trackColor = Color(0xFFEF4444),
                onValueChange = { newR -> emitArgb(ColorMath.rgbToArgb(newR, g, b)) }
            )
            RgbSliderRow(
                label = "G",
                value = g,
                trackColor = Color(0xFF10B981),
                onValueChange = { newG -> emitArgb(ColorMath.rgbToArgb(r, newG, b)) }
            )
            RgbSliderRow(
                label = "B",
                value = b,
                trackColor = Color(0xFF3B82F6),
                onValueChange = { newB -> emitArgb(ColorMath.rgbToArgb(r, g, newB)) }
            )

            // Hex Direct Input + Paste
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.uppercase()
                        val parsed = ColorMath.parseHexToArgb(raw)
                        if (parsed != null) {
                            hexError = false
                            val hsv = ColorMath.argbToHsv(parsed)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                            onColorChanged(parsed, autoFixOnColor)
                        } else {
                            hexError = true
                        }
                    },
                    label = { Text("HEX (#RRGGBB)") },
                    isError = hexError,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            val clipText = clipboard.getText()?.text
                            val parsed = clipText?.let { ColorMath.parseHexToArgb(it) }
                            if (parsed != null) {
                                emitArgb(parsed)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = "لصق كود اللون"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hex_color_input")
                )
            }

            // Quick Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ألوان سريعة",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    quickSwatches.forEach { swatchArgb ->
                        val isSelected = (swatchArgb and 0x00FFFFFFL) == (currentArgb and 0x00FFFFFFL)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ColorMath.argbToColor(swatchArgb))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { emitArgb(swatchArgb) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = ColorMath.argbToColor(ColorMath.bestOnColor(swatchArgb)),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!role.tokenKey.startsWith("on") && role != ColorRole.OUTLINE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ضبط لون النص المقابل تلقائياً للوضوح",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoFixOnColor,
                        onCheckedChange = { autoFixOnColor = it }
                    )
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("apply_color_done_button")
            ) {
                Text("اعتماد اللون")
            }
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    trackColor: Color,
    onValueChange: (Int) -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = trackColor,
                modifier = Modifier.width(18.dp)
            )
            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange(it.roundToInt()) },
                valueRange = 0f..255f,
                colors = SliderDefaults.colors(
                    thumbColor = trackColor,
                    activeTrackColor = trackColor
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value.toString().padStart(3, ' '),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(32.dp)
            )
        }
    }
}
