package com.partsez.logostudio.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import kotlin.math.atan2
import kotlin.math.hypot
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.Dp
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.partsez.logostudio.ui.theme.Kofe
import com.partsez.logostudio.ui.theme.Shaftoly
import com.partsez.logostudio.ui.theme.ShaftolyLight
import kotlinx.coroutines.launch

@Composable
fun EditorScreen() {
    val state = remember { EditorState() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var dialog by remember { mutableStateOf<String?>(null) }
    var exportOpen by remember { mutableStateOf(false) }
    var bgOpen by remember { mutableStateOf(false) }
    var exportName by remember { mutableStateOf("partsez-logo") }
    var exportFormat by remember { mutableStateOf(ExportFormat.PNG) }
    val captureLayer = rememberGraphicsLayer()

    fun soon(name: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar("$name: indiki bolekde goshular")
        }
    }

    fun msg(text: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(text)
        }
    }

    suspend fun capture(): Bitmap? {
        if (state.layers.none { it.visible } && state.bgColor == null) {
            msg("Dizayn bosh: ilki tekst goshun")
            return null
        }
        val oldGrid = state.showGrid
        state.showGrid = false
        state.select(null)
        withFrameNanos { }
        withFrameNanos { }
        val bmp = try {
            Exporter.capture(captureLayer)
        } catch (e: Exception) {
            null
        }
        state.showGrid = oldGrid
        return bmp
    }

    fun doExport(share: Boolean) {
        scope.launch {
            val bmp = capture() ?: return@launch
            val uri = withContext(Dispatchers.IO) {
                Exporter.save(context, bmp, exportFormat, exportName)
            }
            if (uri == null) {
                msg("Saklap bolmady")
            } else if (share) {
                Exporter.share(context, uri, exportFormat)
            } else {
                msg("Saklandy: Pictures/PartsezStudio")
            }
            exportOpen = false
        }
    }

    fun onMenu(key: String, label: String) {
        when (key) {
            "save" -> exportOpen = true
            "share" -> doExport(true)
            "new" -> dialog = "new"
            "clear" -> state.clearAll()
            "grid" -> state.showGrid = !state.showGrid
            "exit" -> dialog = "exit"
            else -> soon(label)
        }
    }

    BackHandler {
        when {
            bgOpen -> bgOpen = false
            state.layersOpen -> state.layersOpen = false
            state.selectedId != null -> state.select(null)
            else -> dialog = "exit"
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Checkerboard(Modifier.fillMaxSize())
                Artboard(state, captureLayer, Modifier.align(Alignment.Center), onEditText = { dialog = "text" })
                if (state.layersOpen) {
                    LayersPanel(
                        state,
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 8.dp, end = 8.dp, top = 68.dp)
                    )
                }
                if (bgOpen) {
                    BgPlusButton(state, Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 8.dp))
                }
                TopBar(
                    state = state,
                    modifier = Modifier.align(Alignment.TopCenter),
                    onMenu = { k, l -> onMenu(k, l) }
                )
            }
            val sel = state.selectedLayer
            if (bgOpen) {
                BgPanel(state, onClose = { bgOpen = false })
            } else if (sel != null && !sel.locked) {
                TextEditorPanel(state, sel, onEditText = { dialog = "text" })
            } else {
                BottomPanel(
                    onTool = { name ->
                        when (name) {
                            "Tekst" -> dialog = "newtext"
                            "Fon" -> { state.select(null); bgOpen = true }
                            "Saklamak" -> exportOpen = true
                            else -> soon(name)
                        }
                    }
                )
            }
        }
    }

    EditorSheets(
        exportOpen = exportOpen,
        bgOpen = bgOpen,
        state = state,
        name = exportName,
        onName = { exportName = it },
        format = exportFormat,
        onFormat = { exportFormat = it },
        onSave = { doExport(false) },
        onShare = { doExport(true) },
        onCloseExport = { exportOpen = false },
        onCloseBg = { bgOpen = false }
    )

    when (dialog) {
        "text" -> {
            val cur = state.selectedLayer
            if (cur == null) {
                dialog = null
            } else {
                EditTextDialog(
                    initial = cur.text,
                    onConfirm = { t ->
                        state.change(cur.id) { it.copy(text = t) }
                        dialog = null
                    },
                    onDismiss = { dialog = null }
                )
            }
        }
        "newtext" -> EditTextDialog(
            initial = "",
            title = "Tekst girizin",
            placeholder = "Bir zat yazyn...",
            confirmLabel = "Gosmak",
            onConfirm = { t ->
                state.addText(t)   // tekst goshulyar we saylanyar -> shrift paneli cykyar
                dialog = null
            },
            onDismiss = { dialog = null }
        )
        "new" -> ConfirmDialog(
            title = "Taze dizayn doretmelimi?",
            text = "Hazirki gatlaklar pozular.",
            confirm = "Doret",
            onConfirm = {
                state.clearAll()
                state.bgColor = null
                state.bgColor2 = null
                state.bgGradient = false
                state.bgTexture = -1
                state.bgStop = 0
                state.showGrid = false
                state.layersOpen = false
                dialog = null
            },
            onDismiss = { dialog = null }
        )
        "exit" -> ConfirmDialog(
            title = "Cykmaga ynamynyz barmy?",
            text = "Dizayn saklanmasa ucar.",
            confirm = "Cykmak",
            onConfirm = {
                dialog = null
                (context as? Activity)?.finish()
            },
            onDismiss = { dialog = null }
        )
    }
}

@Composable
private fun EditorSheets(
    exportOpen: Boolean,
    bgOpen: Boolean,
    state: EditorState,
    name: String,
    onName: (String) -> Unit,
    format: ExportFormat,
    onFormat: (ExportFormat) -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onCloseExport: () -> Unit,
    onCloseBg: () -> Unit
) {
    if (exportOpen) {
        ExportSheet(name, onName, format, onFormat, onSave, onShare, onCloseExport)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Otkaz") } },
        containerColor = Color.White
    )
}

@Composable
fun EditTextDialog(
    initial: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Teksti uytget",
    placeholder: String = "",
    confirmLabel: String = "Bolya"
) {
    var value by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                placeholder = { Text(placeholder) },
                modifier = Modifier.focusRequester(focus),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done)
            )
        },
        confirmButton = {
            TextButton(onClick = { if (value.isNotBlank()) onConfirm(value) }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Otkaz") } },
        containerColor = Color.White
    )
}

@Composable
fun Checkerboard(
    modifier: Modifier = Modifier,
    cellSize: Dp = 12.dp,
    darkColor: Color = Color(0xFFCCCCCC)
) {
    Canvas(modifier) {
        val cell = cellSize.toPx()
        val cols = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1
        drawRect(Color.White)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if ((r + c) % 2 == 0) {
                    drawRect(
                        color = darkColor,
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell)
                    )
                }
            }
        }
    }
}

@Composable
fun GridOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val step = 20.dp.toPx()
        var x = 0f
        var i = 0
        while (x <= size.width) {
            val big = i % 5 == 0
            drawLine(
                color = if (big) Color(0xFFB0B0B0) else Color(0xFFE0E0E0),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = if (big) 1.5f else 1f
            )
            x += step
            i++
        }
        var y = 0f
        i = 0
        while (y <= size.height) {
            val big = i % 5 == 0
            drawLine(
                color = if (big) Color(0xFFB0B0B0) else Color(0xFFE0E0E0),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = if (big) 1.5f else 1f
            )
            y += step
            i++
        }
    }
}

@Composable
fun Artboard(
    state: EditorState,
    captureLayer: GraphicsLayer,
    modifier: Modifier = Modifier,
    onEditText: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(1.dp, Color(0xFFB0B0B0))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.select(null) },
        contentAlignment = Alignment.Center
    ) {
        // seffaf fon: ownuk checkerboard (eksporta girmeyar)
        if (state.bgColor == null) {
            Checkerboard(
                Modifier.fillMaxSize(),
                cellSize = 10.dp,
                darkColor = Color(0xFFEDEDED)
            )
        }
        // Only this Box is exported
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    captureLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(captureLayer)
                }
                .drawBehind { drawBg(state) },
            contentAlignment = Alignment.Center
        ) {
            state.layers.forEach { layer ->
                if (layer.visible) {
                    LayerView(state, layer, layer.id == state.selectedId, onEditText)
                }
            }
        }
        if (state.showGrid) GridOverlay(Modifier.fillMaxSize())
        if (state.layers.isEmpty() && state.bgColor == null) {
            Text(
                text = "Logo shu yerde doreyar",
                color = Color(0xFFBDBDBD),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun RoundButton(
    icon: ImageVector,
    desc: String,
    enabled: Boolean = true,
    active: Boolean = false,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(56.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (active) Kofe else Shaftoly,
            contentColor = if (active) Color.White else Color.Black,
            disabledContainerColor = Shaftoly.copy(alpha = 0.5f),
            disabledContentColor = Color.Black.copy(alpha = 0.35f)
        )
    ) {
        Icon(icon, contentDescription = desc, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun TopBar(
    state: EditorState,
    modifier: Modifier = Modifier,
    onMenu: (String, String) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundButton(Icons.Filled.Layers, "Gatlaklar", active = state.layersOpen) {
            state.layersOpen = !state.layersOpen
        }
        Spacer(Modifier.weight(1f))
        RoundButton(Icons.Filled.GridOn, "Setka", active = state.showGrid) {
            state.showGrid = !state.showGrid
        }
        Spacer(Modifier.size(6.dp))
        RoundButton(Icons.AutoMirrored.Filled.Undo, "Yza", enabled = state.canUndo) {
            state.undo()
        }
        Spacer(Modifier.size(6.dp))
        RoundButton(Icons.AutoMirrored.Filled.Redo, "One", enabled = state.canRedo) {
            state.redo()
        }
        Spacer(Modifier.size(6.dp))
        Box {
            RoundButton(Icons.Filled.Menu, "Menyu") { menuOpen = true }
            MainMenu(
                expanded = menuOpen,
                gridOn = state.showGrid,
                onDismiss = { menuOpen = false },
                onPick = { k, l -> onMenu(k, l) }
            )
        }
    }
}

private data class MenuEntry(val key: String, val label: String, val icon: ImageVector)

@Composable
fun MainMenu(
    expanded: Boolean,
    gridOn: Boolean,
    onDismiss: () -> Unit,
    onPick: (String, String) -> Unit
) {
    val group1 = listOf(
        MenuEntry("new", "Taze doret!", Icons.Filled.NoteAdd),
        MenuEntry("drafts", "Garalamalar", Icons.Filled.FolderOpen),
        MenuEntry("save", "Saklamak", Icons.Filled.Save),
        MenuEntry("share", "Paylasmak", Icons.Filled.Share)
    )
    val group2 = listOf(
        MenuEntry("draw", "Cyzmak", Icons.Filled.Brush),
        MenuEntry("clear", "Arassalamak", Icons.Filled.CleaningServices),
        MenuEntry("selectall", "Hemmesini saylamak", Icons.Filled.SelectAll),
        MenuEntry("grid", if (gridOn) "Setka: acyk" else "Setka: yapyk", Icons.Filled.GridOn),
        MenuEntry("zoom", "Ulaltmak", Icons.Filled.ZoomIn),
        MenuEntry("canvas", "Polotno olcegi", Icons.Filled.AspectRatio)
    )
    val group3 = listOf(
        MenuEntry("buy", "Satyn almak", Icons.Filled.ShoppingCart),
        MenuEntry("account", "Hasabym", Icons.Filled.AccountCircle)
    )
    val group4 = listOf(
        MenuEntry("howto", "How-To wideo", Icons.Filled.PlayCircle),
        MenuEntry("terms", "Ulanysh sertleri", Icons.Filled.Description),
        MenuEntry("contact", "Kontakt", Icons.Filled.AlternateEmail),
        MenuEntry("settings", "Sazlamalar", Icons.Filled.Settings),
        MenuEntry("exit", "Cykmak", Icons.AutoMirrored.Filled.Logout)
    )
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        listOf(group1, group2, group3, group4).forEachIndexed { gi, group ->
            if (gi > 0) HorizontalDivider()
            group.forEach { e ->
                DropdownMenuItem(
                    text = { Text(e.label) },
                    leadingIcon = { Icon(e.icon, contentDescription = null) },
                    onClick = {
                        onDismiss()
                        onPick(e.key, e.label)
                    }
                )
            }
        }
    }
}

@Composable
fun LayersPanel(state: EditorState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(8.dp)) {
            Column(
                modifier = Modifier
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (state.layers.isEmpty()) {
                    Text(
                        text = "Gatlak yok. Tekst goshup gor.",
                        modifier = Modifier.padding(12.dp),
                        color = Color.Gray
                    )
                }
                state.layers.asReversed().forEach { layer ->
                    LayerRow(state, layer)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFD0D0D0), RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.size(12.dp))
                Text("Fon", color = Color.Gray)
            }
        }
    }
}

@Composable
fun LayerRow(state: EditorState, layer: LogoLayer) {
    val selected = layer.id == state.selectedId
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) ShaftolyLight else Color.Transparent)
            .clickable { state.select(layer.id) }
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF3C3C3C)),
            contentAlignment = Alignment.Center
        ) {
            Text(layer.text.take(5), color = Color(layer.color), fontSize = 10.sp, maxLines = 1)
        }
        Spacer(Modifier.size(8.dp))
        Text(
            text = layer.name,
            modifier = Modifier
                .weight(1f)
                .alpha(if (layer.visible) 1f else 0.4f),
            maxLines = 1
        )
        SmallIcon(if (layer.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff) {
            state.toggleVisible(layer.id)
        }
        SmallIcon(if (layer.locked) Icons.Filled.Lock else Icons.Filled.LockOpen) {
            state.toggleLock(layer.id)
        }
        SmallIcon(Icons.Filled.KeyboardArrowUp) { state.moveUp(layer.id) }
        SmallIcon(Icons.Filled.KeyboardArrowDown) { state.moveDown(layer.id) }
        SmallIcon(Icons.Filled.Delete) { state.delete(layer.id) }
    }
}

@Composable
fun SmallIcon(icon: ImageVector, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun BottomPanel(onTool: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolCard(Icons.Filled.Interests, "Nyshan") { onTool("Nyshan") }
            ToolCard(Icons.Filled.TextFields, "Tekst") { onTool("Tekst") }
            ToolCard(Icons.Filled.PhotoCamera, "Surat") { onTool("Surat") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolCard(Icons.Filled.EmojiEmotions, "Stiker") { onTool("Stiker") }
            ToolCard(Icons.Filled.Brush, "Cyzmak") { onTool("Cyzmak") }
            ToolCard(Icons.Filled.Wallpaper, "Fon") { onTool("Fon") }
        }
        Button(
            onClick = { onTool("Saklamak") },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.Save, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Saklamak", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun RowScope.ToolCard(icon: ImageVector, label: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(30.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}


@Composable
private fun CornerHandle(icon: ImageVector, desc: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.5.dp, Color(0xFF444444), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = Color(0xFF222222), modifier = Modifier.size(18.dp))
    }
}

/** Bir tekst gatlagy + saylananda 4 burcdaky dolandyryjy dugmeler. */
@Composable
private fun LayerView(
    state: EditorState,
    layer: LogoLayer,
    selected: Boolean,
    onEditText: () -> Unit
) {
    val density = LocalDensity.current.density
    val cur by rememberUpdatedState(layer)
    var boxCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    val rotCoords = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val sizeCoords = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val showHandles = selected && !layer.locked
    val pad = if (showHandles) 36.dp else 0.dp

    fun center(): Offset? = boxCoords?.boundsInWindow()?.center

    Box(
        modifier = Modifier
            .wrapContentSize(unbounded = true)
            .offset(x = layer.offsetX.dp, y = layer.offsetY.dp)
            .graphicsLayer { rotationZ = layer.rotation }
            .onGloballyPositioned { boxCoords = it }
    ) {
        StyledText(
            layer = layer,
            modifier = Modifier
                .padding(pad)
                .graphicsLayer { alpha = layer.opacity }
                .then(if (selected) Modifier.border(1.dp, Kofe) else Modifier)
                .pointerInput(layer.id, layer.locked) {
                    detectTapGestures(onTap = { state.select(layer.id) })
                }
                .pointerInput(layer.id, layer.locked) {
                    detectDragGestures(
                        onDragStart = { if (!layer.locked) state.select(layer.id) },
                        onDragEnd = { state.endLive() },
                        onDragCancel = { state.endLive() }
                    ) { change, drag ->
                        change.consume()
                        if (!layer.locked) {
                            state.live(layer.id) {
                                it.copy(
                                    offsetX = it.offsetX + drag.x / density,
                                    offsetY = it.offsetY + drag.y / density
                                )
                            }
                        }
                    }
                }
        )

        if (showHandles) {
            // Cep yokary: menyu
            Box(Modifier.align(Alignment.TopStart)) {
                CornerHandle(
                    Icons.Filled.Menu, "Menyu",
                    Modifier.clickable { menuOpen = true }
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = Color.White
                ) {
                    DropdownMenuItem(
                        text = { Text("Teksti uytget") },
                        leadingIcon = { Icon(Icons.Filled.Edit, null) },
                        onClick = { menuOpen = false; onEditText() }
                    )
                    DropdownMenuItem(
                        text = { Text("Nusga") },
                        leadingIcon = { Icon(Icons.Filled.ContentCopy, null) },
                        onClick = { menuOpen = false; state.duplicate(layer.id) }
                    )
                    DropdownMenuItem(
                        text = { Text("Gulplamak") },
                        leadingIcon = { Icon(Icons.Filled.Lock, null) },
                        onClick = { menuOpen = false; state.toggleLock(layer.id) }
                    )
                }
            }

            // Sag yokary: pozmak
            CornerHandle(
                Icons.Filled.Close, "Pozmak",
                Modifier
                    .align(Alignment.TopEnd)
                    .clickable { state.delete(layer.id) }
            )

            // Cep asak: aylamak
            CornerHandle(
                Icons.Filled.Autorenew, "Aylamak",
                Modifier
                    .align(Alignment.BottomStart)
                    .onGloballyPositioned { rotCoords[0] = it }
                    .pointerInput(layer.id) {
                        var startAng = 0f
                        var startRot = 0f
                        fun ang(p: Offset, c: Offset) =
                            Math.toDegrees(atan2((p.y - c.y).toDouble(), (p.x - c.x).toDouble())).toFloat()
                        detectDragGestures(
                            onDragStart = { o ->
                                val c = center()
                                val p = rotCoords[0]?.localToWindow(o)
                                if (c != null && p != null) {
                                    startAng = ang(p, c)
                                    startRot = cur.rotation
                                }
                            },
                            onDragEnd = { state.endLive() },
                            onDragCancel = { state.endLive() }
                        ) { change, _ ->
                            change.consume()
                            val c = center()
                            val p = rotCoords[0]?.localToWindow(change.position)
                            if (c != null && p != null) {
                                var r = startRot + (ang(p, c) - startAng)
                                while (r > 180f) r -= 360f
                                while (r < -180f) r += 360f
                                state.live(layer.id) { it.copy(rotation = r) }
                            }
                        }
                    }
            )

            // Sag asak: olcegini uytgetmek
            CornerHandle(
                Icons.Filled.CloseFullscreen, "Olcegi",
                Modifier
                    .align(Alignment.BottomEnd)
                    .onGloballyPositioned { sizeCoords[0] = it }
                    .pointerInput(layer.id) {
                        var startDist = 1f
                        var startSize = 48f
                        detectDragGestures(
                            onDragStart = { o ->
                                val c = center()
                                val p = sizeCoords[0]?.localToWindow(o)
                                if (c != null && p != null) {
                                    startDist = hypot(p.x - c.x, p.y - c.y).coerceAtLeast(1f)
                                    startSize = cur.size
                                }
                            },
                            onDragEnd = { state.endLive() },
                            onDragCancel = { state.endLive() }
                        ) { change, _ ->
                            change.consume()
                            val c = center()
                            val p = sizeCoords[0]?.localToWindow(change.position)
                            if (c != null && p != null) {
                                val d = hypot(p.x - c.x, p.y - c.y)
                                val ns = (startSize * d / startDist).coerceIn(12f, 300f)
                                state.live(layer.id) { it.copy(size = ns) }
                            }
                        }
                    }
            )
        }
    }
}
