package com.partsez.logostudio.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.layer.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class ExportFormat(val label: String, val ext: String, val mime: String) {
    PNG("PNG", "png", "image/png"),
    JPG("JPG", "jpg", "image/jpeg"),
    WEBP("WEBP", "webp", "image/webp")
}

object Exporter {

    suspend fun capture(layer: GraphicsLayer): Bitmap {
        val src = layer.toImageBitmap().asAndroidBitmap()
        return src.copy(Bitmap.Config.ARGB_8888, false)
    }

    /** Pictures/PartsezStudio papkasyna saklayar (permission gerek dal, Android 10+). */
    fun save(context: Context, bmp: Bitmap, fmt: ExportFormat, baseName: String): Uri? {
        val safe = baseName.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "logo" }
        val fileName = safe + "-" + System.currentTimeMillis() + "." + fmt.ext

        val out: Bitmap = if (fmt == ExportFormat.JPG) {
            val b = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
            val c = AndroidCanvas(b)
            c.drawColor(android.graphics.Color.WHITE)
            c.drawBitmap(bmp, 0f, 0f, null)
            b
        } else bmp

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, fmt.mime)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PartsezStudio")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        val ok = try {
            resolver.openOutputStream(uri)?.use { os ->
                when (fmt) {
                    ExportFormat.PNG -> out.compress(Bitmap.CompressFormat.PNG, 100, os)
                    ExportFormat.JPG -> out.compress(Bitmap.CompressFormat.JPEG, 95, os)
                    ExportFormat.WEBP -> out.compress(Bitmap.CompressFormat.WEBP_LOSSLESS, 100, os)
                }
            } ?: false
        } catch (e: Exception) {
            false
        }
        if (!ok) {
            resolver.delete(uri, null, null)
            return null
        }
        val done = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
        resolver.update(uri, done, null, null)
        return uri
    }

    fun share(context: Context, uri: Uri, fmt: ExportFormat) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = fmt.mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Paylasmak"))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    name: String,
    onName: (String) -> Unit,
    format: ExportFormat,
    onFormat: (ExportFormat) -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Saklamak", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = onName,
                label = { Text("Fayl ady") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportFormat.entries.forEach { f ->
                    FilterChip(
                        selected = f == format,
                        onClick = { onFormat(f) },
                        label = { Text(f.label) }
                    )
                }
            }
            Text(
                text = if (format == ExportFormat.JPG)
                    "JPG: seffaf yerler ak bolup saklanyar."
                else
                    "Seffaf fon saklanyar.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Saklamak: " + format.label, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Paylasmak")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BgSheet(state: EditorState, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Fon", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.bgColor == null,
                    onClick = { state.bgColor = null },
                    label = { Text("Seffaf") }
                )
                FilterChip(
                    selected = state.bgColor != null,
                    onClick = { if (state.bgColor == null) state.bgColor = 0xFFFFFFFF.toInt() },
                    label = { Text("Reng") }
                )
            }
            ColorPicker(
                color = state.bgColor ?: 0xFFFFFFFF.toInt(),
                onChange = { c -> state.bgColor = c },
                onEnd = { },
                onPreset = { c -> state.bgColor = c }
            )
        }
    }
}
