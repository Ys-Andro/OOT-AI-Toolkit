package com.ysandro.ootaitoolkit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ysandro.ootaitoolkit.data.texture.TextureItem

@Composable
fun TextureLabScreen(
    textures: List<TextureItem>,
    selectedIds: Set<String>,
    isBusy: Boolean,
    modelReady: Boolean,
    onImport: () -> Unit,
    onDownloadAi: () -> Unit,
    onEnhanceSelected: () -> Unit,
    onExport: (String) -> Unit,
    onToggleSelection: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var titleId by rememberSaveable { mutableStateOf("0004000000033500") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text("Texture Lab", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Prepara texturas PNG para Citra MMJ. Los originales nunca se sobrescriben.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onImport,
                enabled = !isBusy,
                modifier = Modifier.weight(1f)
            ) { Text("Importar") }
            OutlinedButton(
                onClick = onDownloadAi,
                enabled = !isBusy && !modelReady,
                modifier = Modifier.weight(1f)
            ) { Text(if (modelReady) "IA lista" else "Descargar IA 18.4 MB") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onEnhanceSelected,
                enabled = !isBusy && modelReady &&
                    textures.any { it.id in selectedIds && !it.isEnhanced && it.file.extension.equals("png", true) },
                modifier = Modifier.weight(1f)
            ) { Text("Mejorar x4") }
            OutlinedButton(
                onClick = { onExport(titleId.trim()) },
                enabled = !isBusy && selectedIds.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) { Text("Exportar ZIP") }
        }

        OutlinedTextField(
            value = titleId,
            onValueChange = { value ->
                titleId = value.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.take(16)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Title ID del juego") },
            supportingText = { Text("Ocarina of Time 3D USA: 0004000000033500") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
        )

        Text(
            if (modelReady) "Real-ESRGAN x4 instalado · procesamiento local en el telefono"
            else "El modelo se descarga una vez y despues trabaja sin conexion",
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.labelSmall
        )

        if (textures.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tu biblioteca esta vacia", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Importa las texturas PNG que hayas obtenido mediante la funcion de volcado de texturas del emulador.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                "${textures.size} recursos · ${selectedIds.size} seleccionados",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(textures, key = { it.id }) { texture ->
                    TextureRow(
                        item = texture,
                        selected = texture.id in selectedIds,
                        onSelected = { checked -> onToggleSelection(texture.id, checked) }
                    )
                }
            }
        }

        if (isBusy) {
            Text(
                "Procesando archivos en segundo plano...",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun TextureRow(
    item: TextureItem,
    selected: Boolean,
    onSelected: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = selected, onCheckedChange = onSelected)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(item.file.name, style = MaterialTheme.typography.titleSmall)
                val dimensions = if (item.width > 0 && item.height > 0) {
                    "${item.width} × ${item.height}"
                } else {
                    "Dimensiones no disponibles"
                }
                Text(
                    "$dimensions · ${item.mimeType} · ${formatBytes(item.sizeBytes)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                if (item.isEnhanced) {
                    Text(
                        "SALIDA REAL-ESRGAN x4",
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val kilobytes = bytes / 1024.0
    return if (kilobytes < 1024.0) {
        String.format("%.0f KB", kilobytes)
    } else {
        String.format("%.2f MB", kilobytes / 1024.0)
    }
}
