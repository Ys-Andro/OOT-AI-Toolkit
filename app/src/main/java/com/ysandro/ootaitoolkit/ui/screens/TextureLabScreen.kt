package com.ysandro.ootaitoolkit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ysandro.ootaitoolkit.data.texture.TextureItem

@Composable
fun TextureLabScreen(
    textures: List<TextureItem>,
    selectedIds: Set<String>,
    isBusy: Boolean,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onToggleSelection: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Texture Lab", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Importa imagenes PNG, JPG o WebP. Los originales se guardan en el espacio privado de la aplicacion.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onImport,
                enabled = !isBusy,
                modifier = Modifier.weight(1f)
            ) {
                Text("Importar")
            }
            OutlinedButton(
                onClick = onExport,
                enabled = !isBusy && selectedIds.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Exportar ZIP (${selectedIds.size})")
            }
        }

        if (textures.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tu biblioteca esta vacia", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Importa una o varias imagenes para comenzar a inspeccionar recursos.",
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(textures, key = { it.id }) { item ->
                    TextureRow(
                        item = item,
                        selected = item.id in selectedIds,
                        onSelected = { checked -> onToggleSelection(item.id, checked) }
                    )
                }
            }
        }

        if (isBusy) {
            Text(
                "Procesando archivos...",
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
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = selected, onCheckedChange = onSelected)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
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
