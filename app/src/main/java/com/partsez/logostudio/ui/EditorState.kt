package com.partsez.logostudio.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class LogoLayer(
    val id: Int,
    val name: String,
    val text: String,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val fontIdx: Int = 0,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val size: Float = 48f,
    val spacing: Float = 0f,
    val color: Int = 0xFF4285F4.toInt(),
    val rotation: Float = 0f,
    val opacity: Float = 1f,
    val outlineW: Float = 0f,
    val outlineColor: Int = 0xFF000000.toInt(),
    val shadowBlur: Float = 0f,
    val shadowX: Float = 0f,
    val shadowY: Float = 0f,
    val shadowColor: Int = 0xFF000000.toInt(),
    val visible: Boolean = true,
    val locked: Boolean = false
)

class EditorState {
    // index 0 = bottom layer, last = top layer
    var layers by mutableStateOf(listOf<LogoLayer>())
        private set
    var selectedId by mutableStateOf<Int?>(null)
        private set
    var showGrid by mutableStateOf(false)
    // null = seffaf (transparent) fon
    var bgColor by mutableStateOf<Int?>(null)
    var bgColor2 by mutableStateOf<Int?>(null)
    var bgGradient by mutableStateOf(false)
    var bgTexture by mutableStateOf(-1)
    var bgStop by mutableStateOf(0)
    var layersOpen by mutableStateOf(false)
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    val selectedLayer: LogoLayer?
        get() = layers.firstOrNull { it.id == selectedId }

    private var nextId = 1
    private var liveOpen = false
    private val undoStack = ArrayList<List<LogoLayer>>()
    private val redoStack = ArrayList<List<LogoLayer>>()

    private fun pushUndo() {
        undoStack.add(layers)
        if (undoStack.size > 60) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun commit(newList: List<LogoLayer>) {
        pushUndo()
        layers = newList
        refresh()
    }

    private fun refresh() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
        if (selectedId != null && layers.none { it.id == selectedId }) selectedId = null
    }

    fun addText(text: String) {
        val id = nextId++
        val off = (layers.size % 4) * 40f
        commit(layers + LogoLayer(id = id, name = "Tekst $id", text = text, offsetY = off))
        selectedId = id
    }

    fun duplicate(id: Int) {
        val l = layers.firstOrNull { it.id == id } ?: return
        val nid = nextId++
        commit(
            layers + l.copy(
                id = nid,
                name = "Tekst $nid",
                offsetX = l.offsetX + 16f,
                offsetY = l.offsetY + 16f,
                locked = false
            )
        )
        selectedId = nid
    }

    fun select(id: Int?) {
        endLive()
        selectedId = id
    }

    // Slider / drag changes: one undo step per gesture
    fun live(id: Int, f: (LogoLayer) -> LogoLayer) {
        if (!liveOpen) {
            pushUndo()
            liveOpen = true
        }
        layers = layers.map { if (it.id == id) f(it) else it }
        refresh()
    }

    fun endLive() {
        liveOpen = false
    }

    // Single tap changes (toggle, preset color)
    fun change(id: Int, f: (LogoLayer) -> LogoLayer) {
        endLive()
        commit(layers.map { if (it.id == id) f(it) else it })
    }

    fun toggleVisible(id: Int) = change(id) { it.copy(visible = !it.visible) }

    fun toggleLock(id: Int) = change(id) { it.copy(locked = !it.locked) }

    fun delete(id: Int) {
        val l = layers.firstOrNull { it.id == id } ?: return
        if (l.locked) return
        endLive()
        commit(layers.filter { it.id != id })
    }

    fun moveUp(id: Int) {
        val i = layers.indexOfFirst { it.id == id }
        if (i < 0 || i == layers.lastIndex || layers[i].locked) return
        val m = layers.toMutableList()
        m.add(i + 1, m.removeAt(i))
        commit(m)
    }

    fun moveDown(id: Int) {
        val i = layers.indexOfFirst { it.id == id }
        if (i <= 0 || layers[i].locked) return
        val m = layers.toMutableList()
        m.add(i - 1, m.removeAt(i))
        commit(m)
    }

    fun clearAll() {
        endLive()
        if (layers.isNotEmpty()) commit(emptyList())
        selectedId = null
    }

    fun undo() {
        endLive()
        if (undoStack.isEmpty()) return
        redoStack.add(layers)
        layers = undoStack.removeAt(undoStack.lastIndex)
        refresh()
    }

    fun redo() {
        endLive()
        if (redoStack.isEmpty()) return
        undoStack.add(layers)
        layers = redoStack.removeAt(redoStack.lastIndex)
        refresh()
    }
}
