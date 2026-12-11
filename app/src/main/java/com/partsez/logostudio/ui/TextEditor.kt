package com.partsez.logostudio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.partsez.logostudio.ui.theme.Kofe
import kotlin.math.roundToInt

class FontChoice(val name: String, val family: FontFamily)

val FontChoices = listOf(
    FontChoice("Standart", FontFamily.SansSerif),
    FontChoice("Serif", FontFamily.Serif),
    FontChoice("Mono", FontFamily.Monospace),
    FontChoice("Kursiw", FontFamily.Cursive),
    FontChoice("Ince", FontFamily(Font(DeviceFontFamilyName("sans-serif-light")))),
    FontChoice("Dar", FontFamily(Font(DeviceFontFamilyName("sans-serif-condensed")))),
    FontChoice("Orta", FontFamily(Font(DeviceFontFamilyName("sans-serif-medium")))),
    FontChoice("Gara", FontFamily(Font(DeviceFontFamilyName("sans-serif-black"))))
)

val PresetColors: List<Int> = listOf(
    0xFF000000, 0xFFFFFFFF, 0xFF4285F4, 0xFFEA4335, 0xFFFBBC05,
    0xFF34A853, 0xFFFF6D00, 0xFF9C27B0, 0xFF795548, 0xFF00BCD4
).map { it.toInt() }

/** Gatlagyn tekstini stil bilen cyzyar (kontur + kolege bilen). */
@Composable
fun StyledText(layer: LogoLayer, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    val base = TextStyle(
        fontFamily = FontChoices[layer.fontIdx.coerceIn(0, FontChoices.lastIndex)].family,
        fontSize = layer.size.sp,
        fontWeight = if (layer.bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (layer.italic) FontStyle.Italic else FontStyle.Normal,
        letterSpacing = layer.spacing.sp,
        textDecoration = if (layer.underline) TextDecoration.Underline else null
    )
    val hasShadow = layer.shadowBlur > 0f || layer.shadowX != 0f || layer.shadowY != 0f
    val shadow = if (hasShadow) {
        Shadow(
            color = Color(layer.shadowColor),
            offset = Offset(layer.shadowX * density, layer.shadowY * density),
            blurRadius = layer.shadowBlur * density
        )
    } else null
    val hasOutline = layer.outlineW > 0f

    Box(modifier) {
        if (hasOutline) {
            Text(
                text = layer.text,
                softWrap = false,
                style = base.copy(
                    color = Color(layer.outlineColor),
                    shadow = shadow,
                    drawStyle = Stroke(width = layer.outlineW * density * 2f, join = StrokeJoin.Round)
                )
            )
        }
        Text(
            text = layer.text,
            softWrap = false,
            style = base.copy(
                color = Color(layer.color),
                shadow = if (hasOutline) null else shadow
            )
        )
    }
}

@Composable
fun TextEditorPanel(state: EditorState, layer: LogoLayer, onEditText: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Shrift", "Forma", "Reng", "Olcheg", "Kontur", "Teni")
    val end = { state.endLive() }
    fun upd(f: (LogoLayer) -> LogoLayer) = state.live(layer.id, f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { i, t ->
                FilterChip(
                    selected = tab == i,
                    onClick = { tab = i },
                    label = { Text(t) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp)
        ) {
            when (tab) {
                0 -> FontTab(state, layer)
                1 -> {
                    LabeledSlider("Ulylyk", layer.size, 12f..160f, { v -> upd { it.copy(size = v) } }, end)
                    LabeledSlider("Aralyk", layer.spacing, -5f..30f, { v -> upd { it.copy(spacing = v) } }, end)
                }
                2 -> ColorPicker(
                    color = layer.color,
                    onChange = { c -> upd { it.copy(color = c) } },
                    onEnd = end,
                    onPreset = { c -> state.change(layer.id) { it.copy(color = c) } }
                )
                3 -> {
                    LabeledSlider("Aylaw", layer.rotation, -180f..180f, { v -> upd { it.copy(rotation = v) } }, end, "${layer.rotation.roundToInt()}")
                    LabeledSlider(
                        "Aydynlyk", layer.opacity, 0.05f..1f,
                        { v -> upd { it.copy(opacity = v) } }, end,
                        "${(layer.opacity * 100).roundToInt()}%"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { state.change(layer.id) { it.copy(offsetX = 0f) } }) {
                            Text("Merkez gorizontal")
                        }
                        OutlinedButton(onClick = { state.change(layer.id) { it.copy(offsetY = 0f) } }) {
                            Text("Merkez wertikal")
                        }
                    }
                }
                4 -> {
                    LabeledSlider("Galynlyk", layer.outlineW, 0f..20f, { v -> upd { it.copy(outlineW = v) } }, end)
                    Text("Kontur rengi", style = MaterialTheme.typography.labelLarge)
                    PresetRow { c -> state.change(layer.id) { it.copy(outlineColor = c, outlineW = if (it.outlineW == 0f) 4f else it.outlineW) } }
                }
                else -> {
                    LabeledSlider("Bulanyk", layer.shadowBlur, 0f..30f, { v -> upd { it.copy(shadowBlur = v) } }, end)
                    LabeledSlider("X", layer.shadowX, -30f..30f, { v -> upd { it.copy(shadowX = v) } }, end)
                    LabeledSlider("Y", layer.shadowY, -30f..30f, { v -> upd { it.copy(shadowY = v) } }, end)
                    Text("Kolege rengi", style = MaterialTheme.typography.labelLarge)
                    PresetRow { c -> state.change(layer.id) { it.copy(shadowColor = c, shadowBlur = if (it.shadowBlur == 0f && it.shadowX == 0f && it.shadowY == 0f) 8f else it.shadowBlur) } }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onEditText) { Icon(Icons.Filled.Edit, contentDescription = "Tekst") }
            FilledTonalIconToggleButton(
                checked = layer.bold,
                onCheckedChange = { v -> state.change(layer.id) { it.copy(bold = v) } }
            ) { Text("B", fontWeight = FontWeight.Bold) }
            FilledTonalIconToggleButton(
                checked = layer.italic,
                onCheckedChange = { v -> state.change(layer.id) { it.copy(italic = v) } }
            ) { Text("I", fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold) }
            FilledTonalIconToggleButton(
                checked = layer.underline,
                onCheckedChange = { v -> state.change(layer.id) { it.copy(underline = v) } }
            ) { Text("U", textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { state.duplicate(layer.id) }) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Nusga")
            }
            IconButton(onClick = { state.delete(layer.id) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Pozmak")
            }
            FilledIconButton(onClick = { state.select(null) }) {
                Icon(Icons.Filled.Check, contentDescription = "Tayyar")
            }
        }
    }
}

@Composable
fun FontTab(state: EditorState, layer: LogoLayer) {
    FontChoices.forEachIndexed { i, f ->
        val sel = i == layer.fontIdx
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (sel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                .clickable { state.change(layer.id) { it.copy(fontIdx = i) } }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${i + 1}.", modifier = Modifier.width(30.dp), color = Color.Gray)
            Text(
                text = layer.text.take(14).ifBlank { f.name },
                fontFamily = f.family,
                fontSize = 22.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text(f.name, color = Color.Gray, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onEnd: () -> Unit,
    display: String = value.roundToInt().toString()
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.width(84.dp), style = MaterialTheme.typography.labelLarge)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            onValueChangeFinished = onEnd,
            valueRange = range,
            modifier = Modifier.weight(1f)
        )
        Text(display, modifier = Modifier.width(42.dp), textAlign = TextAlign.End, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun PresetRow(onPick: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PresetColors.forEach { c ->
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(c))
                    .border(1.dp, Color(0xFFBDBDBD), CircleShape)
                    .clickable { onPick(c) }
            )
        }
    }
}

@Composable
fun ColorPicker(
    color: Int,
    onChange: (Int) -> Unit,
    onEnd: () -> Unit,
    onPreset: (Int) -> Unit
) {
    val tmp = FloatArray(3)
    android.graphics.Color.colorToHSV(color, tmp)
    var hue by remember { mutableFloatStateOf(tmp[0]) }
    val sat = tmp[1]
    val v = tmp[2]

    fun emit(h: Float, s: Float, b: Float) {
        onChange(android.graphics.Color.HSVToColor(floatArrayOf(h, s, b)))
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(color))
                .border(1.dp, Color(0xFFBDBDBD), RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.size(10.dp))
        PresetRow { c ->
            android.graphics.Color.colorToHSV(c, tmp)
            hue = tmp[0]
            onPreset(c)
        }
    }

    // Ton (rainbow)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("Ton", modifier = Modifier.width(84.dp), style = MaterialTheme.typography.labelLarge)
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .padding(horizontal = 6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            (0..6).map { Color(android.graphics.Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f))) }
                        )
                    )
            )
            Slider(
                value = hue,
                onValueChange = { h -> hue = h; emit(h, if (sat < 0.05f) 1f else sat, if (v < 0.05f) 1f else v) },
                onValueChangeFinished = onEnd,
                valueRange = 0f..359f,
                colors = SliderDefaults.colors(
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    thumbColor = Kofe
                )
            )
        }
    }
    LabeledSlider("Doygunlyk", sat, 0f..1f, { s -> emit(hue, s, v) }, onEnd, "${(sat * 100).roundToInt()}%")
    LabeledSlider("Yagtylyk", v, 0f..1f, { b -> emit(hue, sat, b) }, onEnd, "${(v * 100).roundToInt()}%")
}
