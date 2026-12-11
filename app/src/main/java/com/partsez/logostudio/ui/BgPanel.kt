package com.partsez.logostudio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.partsez.logostudio.ui.theme.Kofe
import com.partsez.logostudio.ui.theme.Shaftoly
import kotlin.random.Random

const val BG_TEXTURE_COUNT = 6

/** Fon cyzyar: reng / gradient / tekstura. Artboard we eksport shuny ulanyar. */
fun DrawScope.drawBg(state: EditorState) {
    val c = state.bgColor ?: return
    when {
        state.bgTexture >= 0 -> drawBgTexture(state.bgTexture)
        state.bgGradient -> drawRect(
            Brush.verticalGradient(listOf(Color(c), Color(state.bgColor2 ?: c)))
        )
        else -> drawRect(Color(c))
    }
}

fun DrawScope.drawBgTexture(i: Int) {
    val r = Random(i * 7919 + 13)
    val w = size.width
    val h = size.height
    val u = (size.minDimension / 100f).coerceAtLeast(1f)
    when (i) {
        0 -> {
            drawRect(Color(0xFF05060A))
            val cols = listOf(
                Color(0xFF00C853), Color(0xFFD50000), Color(0xFF6200EA),
                Color(0xFFFF6D00), Color(0xFF00B8D4)
            )
            repeat(16) {
                val col = cols[r.nextInt(cols.size)]
                val ctr = Offset(r.nextFloat() * w, r.nextFloat() * h)
                val rad = (0.2f + r.nextFloat() * 0.35f) * maxOf(w, h)
                drawCircle(
                    Brush.radialGradient(listOf(col.copy(alpha = 0.55f), Color.Transparent), center = ctr, radius = rad),
                    radius = rad,
                    center = ctr
                )
            }
        }
        1 -> {
            drawRect(Color(0xFF5E5E5E))
            val step = u * 1.2f
            var x = 0f
            while (x < w) {
                drawLine(Color.Black.copy(alpha = 0.14f), Offset(x, 0f), Offset(x, h), strokeWidth = step / 2)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(Color.White.copy(alpha = 0.09f), Offset(0f, y), Offset(w, y), strokeWidth = step / 2)
                y += step
            }
        }
        2 -> {
            drawRect(Color(0xFFA9A397))
            var x = 0f
            while (x < w) {
                val t = r.nextFloat()
                val col = if (t < 0.5f) Color.Black else Color.White
                drawLine(col.copy(alpha = 0.10f + r.nextFloat() * 0.2f), Offset(x, 0f), Offset(x, h), strokeWidth = u * (0.3f + r.nextFloat() * 0.8f))
                x += u * (0.5f + r.nextFloat() * 1.2f)
            }
        }
        3 -> {
            drawRect(Color(0xFFD6D9DC))
            var y = 0f
            while (y < h) {
                val col = if (r.nextBoolean()) Color.White else Color(0xFF8E9296)
                drawLine(col.copy(alpha = 0.10f + r.nextFloat() * 0.25f), Offset(0f, y), Offset(w, y), strokeWidth = u * 0.5f)
                y += u * 0.5f
            }
        }
        4 -> {
            drawRect(Color(0xFF3B3B3B))
            val cell = u * 2.5f
            var row = 0
            var y = 0f
            while (y < h) {
                var col = 0
                var x = 0f
                while (x < w) {
                    if ((row + col) % 2 == 0) {
                        drawRect(Color.Black.copy(alpha = 0.22f), Offset(x, y), Size(cell, cell))
                    }
                    col++
                    x += cell
                }
                row++
                y += cell
            }
        }
        else -> {
            drawRect(Color(0xFF6B675B))
            repeat(600) {
                val col = if (r.nextBoolean()) Color.Black else Color.White
                drawCircle(
                    col.copy(alpha = 0.08f + r.nextFloat() * 0.18f),
                    radius = u * (0.4f + r.nextFloat() * 1.4f),
                    center = Offset(r.nextFloat() * w, r.nextFloat() * h)
                )
            }
        }
    }
}

private val PanelPresets = listOf(
    0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0xFFC01919.toInt(), 0xFFE81B1B.toInt(),
    0xFF2BB5CF.toInt(), 0xFF00D0F0.toInt(), 0xFF00E5FF.toInt(), 0xFF5000FF.toInt()
)

@Composable
private fun PanelCircle(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(41.dp)
            .clip(CircleShape)
            .background(Shaftoly)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color.Black, modifier = Modifier.size(22.dp))
    }
}

/** Canvas ustundaki "+" dugme (gradientin 2-nji reng nokadyna cenli) */
@Composable
fun BgPlusButton(state: EditorState, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(41.dp)
            .clip(CircleShape)
            .background(Shaftoly.copy(alpha = 0.85f))
            .border(2.dp, Kofe, CircleShape)
            .clickable {
                if (!state.bgGradient) {
                    state.bgGradient = true
                    state.bgTexture = -1
                    val base = state.bgColor ?: 0xFFFFFFFF.toInt()
                    if (state.bgColor == null) state.bgColor = base
                    if (state.bgColor2 == null) state.bgColor2 = base
                    state.bgStop = 1
                } else {
                    state.bgStop = 1 - state.bgStop
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Reng nokady", tint = Color.Black, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun BgPanel(state: EditorState, onClose: () -> Unit) {
    // acylandaky ahli yagdaýy: X basylsa yzyna gaytarylar
    val orig = remember {
        listOf(state.bgColor, state.bgColor2, state.bgGradient, state.bgTexture, state.bgStop)
    }
    val saved = remember { mutableStateListOf<Int>() }
    var hexOpen by remember { mutableStateOf(false) }

    val cur: Int = if (state.bgGradient && state.bgStop == 1) {
        state.bgColor2 ?: 0xFFFFFFFF.toInt()
    } else {
        state.bgColor ?: 0xFFFFFFFF.toInt()
    }

    val init = remember(state.bgStop, state.bgGradient) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(cur, it) }
    }
    var hue by remember(init) { mutableFloatStateOf(init[0]) }
    var sat by remember(init) { mutableFloatStateOf(init[1]) }
    var vv by remember(init) { mutableFloatStateOf(init[2]) }

    fun setCur(c: Int) {
        state.bgTexture = -1
        if (state.bgGradient && state.bgStop == 1) {
            state.bgColor2 = c
            if (state.bgColor == null) state.bgColor = c
        } else {
            state.bgColor = c
        }
    }

    fun apply(h: Float, s: Float, v: Float) {
        hue = h; sat = s; vv = v
        setCur(android.graphics.Color.HSVToColor(floatArrayOf(h, s, v)))
    }

    fun applyColor(c: Int) {
        val t = FloatArray(3)
        android.graphics.Color.colorToHSV(c, t)
        hue = t[0]; sat = t[1]; vv = t[2]
        setCur(c)
    }

    fun cancel() {
        state.bgColor = orig[0] as Int?
        state.bgColor2 = orig[1] as Int?
        state.bgGradient = orig[2] as Boolean
        state.bgTexture = orig[3] as Int
        state.bgStop = orig[4] as Int
        onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(272.dp)
            .background(Color.White)
    ) {
        // ---- segment: Spleshnoy / Gradient
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 3.dp, start = 56.dp, end = 56.dp)
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF1F1F1))
                .padding(2.dp)
        ) {
            listOf("Reng", "Gradient").forEachIndexed { i, label ->
                val sel = (i == 1) == state.bgGradient
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .then(
                            if (sel) Modifier
                                .background(Color.White)
                                .border(1.dp, Color(0xFFCFCFCF), RoundedCornerShape(14.dp))
                            else Modifier
                        )
                        .clickable {
                            state.bgTexture = -1
                            if (i == 1) {
                                val base = state.bgColor ?: cur
                                state.bgColor = base
                                if (state.bgColor2 == null) {
                                    val t = FloatArray(3)
                                    android.graphics.Color.colorToHSV(base, t)
                                    t[0] = (t[0] + 40f) % 360f
                                    state.bgColor2 = android.graphics.Color.HSVToColor(t)
                                }
                                state.bgGradient = true
                            } else {
                                state.bgGradient = false
                                state.bgStop = 0
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 15.sp, fontWeight = if (sel) FontWeight.Medium else FontWeight.Normal, color = Color.Black)
                }
            }
        }

        // ---- SV kwadrat + Hue zolak
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 62.dp, end = 62.dp, top = 41.dp)
                .height(129.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .drawBehind {
                        drawRect(
                            Brush.horizontalGradient(
                                listOf(Color.White, Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f))))
                            )
                        )
                        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                        val p = Offset(sat * size.width, (1f - vv) * size.height)
                        drawCircle(Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, vv))), 6.dp.toPx(), p)
                        drawCircle(Color.White, 9.dp.toPx(), p, style = Stroke(3.dp.toPx()))
                    }
                    .pointerInput(init) {
                        detectTapGestures { o ->
                            apply(
                                hue,
                                (o.x / size.width).coerceIn(0f, 1f),
                                1f - (o.y / size.height).coerceIn(0f, 1f)
                            )
                        }
                    }
                    .pointerInput(init) {
                        detectDragGestures { ch, _ ->
                            val o = ch.position
                            apply(
                                hue,
                                (o.x / size.width).coerceIn(0f, 1f),
                                1f - (o.y / size.height).coerceIn(0f, 1f)
                            )
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .fillMaxHeight()
                    .drawBehind {
                        val colors = (0..11).map {
                            Color(android.graphics.Color.HSVToColor(floatArrayOf(330f - it * 30f, 1f, 1f)))
                        }
                        drawRoundRect(Brush.verticalGradient(colors), cornerRadius = CornerRadius(8.dp.toPx()))
                        val y = (1f - hue / 330f).coerceIn(0f, 1f) * size.height
                        drawRoundRect(
                            Color.White,
                            topLeft = Offset(-2.dp.toPx(), y - 3.dp.toPx()),
                            size = Size(size.width + 4.dp.toPx(), 6.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx())
                        )
                        drawRoundRect(
                            Color(0xFF888888),
                            topLeft = Offset(-2.dp.toPx(), y - 3.dp.toPx()),
                            size = Size(size.width + 4.dp.toPx(), 6.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                            style = Stroke(1.dp.toPx())
                        )
                    }
                    .pointerInput(init) {
                        detectTapGestures { o ->
                            apply((1f - (o.y / size.height).coerceIn(0f, 1f)) * 330f, if (sat < 0.05f) 1f else sat, if (vv < 0.05f) 1f else vv)
                        }
                    }
                    .pointerInput(init) {
                        detectDragGestures { ch, _ ->
                            apply((1f - (ch.position.y / size.height).coerceIn(0f, 1f)) * 330f, if (sat < 0.05f) 1f else sat, if (vv < 0.05f) 1f else vv)
                        }
                    }
            )
        }

        // ---- reng nokatlary
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 180.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (PanelPresets + saved).forEach { c ->
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .border(1.dp, Color(0xFFBDBDBD), CircleShape)
                        .clickable { applyColor(c) }
                )
            }
        }

        // ---- tekstura + we 2 dugme
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 3.dp, end = 3.dp, bottom = 0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 0 until BG_TEXTURE_COUNT) {
                    Canvas(
                        modifier = Modifier
                            .size(45.dp)
                            .then(
                                if (state.bgTexture == i) Modifier.border(2.dp, Kofe) else Modifier
                            )
                            .clickable {
                                if (state.bgColor == null) state.bgColor = 0xFF000000.toInt()
                                state.bgTexture = i
                            }
                    ) { drawBgTexture(i) }
                }
            }
            Spacer(Modifier.size(6.dp))
            listOf(Icons.Filled.Add, Icons.Filled.AutoFixHigh).forEachIndexed { i, ic ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFCFCFCF), RoundedCornerShape(14.dp))
                        .clickable {
                            if (i == 0) {
                                if (cur !in saved && cur !in PanelPresets) saved.add(cur)
                            } else {
                                val h = Random.nextFloat() * 330f
                                apply(h, 0.55f + Random.nextFloat() * 0.45f, 0.6f + Random.nextFloat() * 0.4f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ic, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.size(6.dp))
            }
        }

        // ---- sol dugmeler
        Box(Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 3.dp)) {
            PanelCircle(Icons.AutoMirrored.Filled.ArrowBack, "Yza") { onClose() }
        }
        Box(Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 95.dp)) {
            PanelCircle(Icons.Filled.Close, "Yatyr") { cancel() }
        }
        Box(Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 140.dp)) {
            PanelCircle(Icons.Filled.GridOn, "Seffaf") {
                state.bgColor = null
                state.bgTexture = -1
                state.bgGradient = false
                state.bgStop = 0
            }
        }

        // ---- sag dugmeler
        Box(Modifier.align(Alignment.TopEnd).padding(end = 3.dp, top = 3.dp)) {
            PanelCircle(Icons.Filled.Check, "Tassykla") { onClose() }
        }
        Text(
            text = "${if (state.bgGradient) state.bgStop + 1 else 1}/2",
            fontSize = 16.sp,
            color = Color.Black,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp, top = 47.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFF1F1F1))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        )
        Box(Modifier.align(Alignment.TopEnd).padding(end = 3.dp, top = 113.dp)) {
            PanelCircle(Icons.Filled.Colorize, "Pipetka") {
                // pipetka: gradientde beyleki reng nokadynyn rengini alyar
                if (state.bgGradient) {
                    val other = if (state.bgStop == 0) state.bgColor2 else state.bgColor
                    if (other != null) applyColor(other)
                }
            }
        }
        Box(Modifier.align(Alignment.TopEnd).padding(end = 3.dp, top = 159.dp)) {
            PanelCircle(Icons.Filled.MoreHoriz, "Kop") { hexOpen = true }
        }
    }

    if (hexOpen) {
        var text by remember {
            mutableStateOf(String.format("%06X", cur and 0xFFFFFF))
        }
        AlertDialog(
            onDismissRequest = { hexOpen = false },
            title = { Text("HEX reng", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { t -> text = t.filter { it.isLetterOrDigit() }.take(6).uppercase() },
                    prefix = { Text("#") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (text.length == 6) {
                        text.toLongOrNull(16)?.let { applyColor((0xFF000000 or it).toInt()) }
                    }
                    hexOpen = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { hexOpen = false }) { Text("Yatyr") } }
        )
    }
}
