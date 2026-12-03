package com.ysandro.ootaitoolkit.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.padding
import com.ysandro.ootaitoolkit.data.texture.TextureItem
import com.ysandro.ootaitoolkit.data.texture.TextureRepository
import com.ysandro.ootaitoolkit.ui.screens.DashboardScreen
import com.ysandro.ootaitoolkit.ui.screens.PerformanceScreen
import com.ysandro.ootaitoolkit.ui.screens.SettingsScreen
import com.ysandro.ootaitoolkit.ui.screens.TextureLabScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ToolkitTab(val label: String) {
    HOME("Inicio"),
    TEXTURES("Texturas"),
    PERFORMANCE("Rendimiento"),
    SETTINGS("Ajustes")
}

@Composable
fun OotAiToolkitApp() {
    val context = LocalContext.current
    val repository = remember(context) { TextureRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableStateOf(ToolkitTab.HOME) }
    var textures by remember { mutableStateOf(emptyList<TextureItem>()) }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var isBusy by remember { mutableStateOf(false) }

    LaunchedEffect(repository) {
        textures = withContext(Dispatchers.IO) { repository.listStored() }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isBusy = true
                try {
                    val report = withContext(Dispatchers.IO) {
                        repository.importUris(uris)
                    }
                    textures = withContext(Dispatchers.IO) { repository.listStored() }
                    selectedIds = textures.map { it.id }.toSet()
                    snackbarHostState.showSnackbar(
                        "Importadas: ${report.importedCount} · Omitidas: ${report.skippedCount}"
                    )
                } catch (error: Exception) {
                    snackbarHostState.showSnackbar(
                        error.message ?: "No se pudieron importar los archivos"
                    )
                } finally {
                    isBusy = false
                }
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { destination ->
        if (destination != null) {
            scope.launch {
                isBusy = true
                try {
                    val selected = textures.filter { it.id in selectedIds }
                    withContext(Dispatchers.IO) {
                        repository.exportZip(destination, selected)
                    }
                    snackbarHostState.showSnackbar("Paquete ZIP creado correctamente")
                } catch (error: Exception) {
                    snackbarHostState.showSnackbar(
                        error.message ?: "No se pudo exportar el paquete"
                    )
                } finally {
                    isBusy = false
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                ToolkitTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        ToolkitTab.HOME -> Icons.Filled.Home
                        ToolkitTab.TEXTURES -> Icons.Filled.Image
                        ToolkitTab.PERFORMANCE -> Icons.Filled.Speed
                        ToolkitTab.SETTINGS -> Icons.Filled.Settings
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            ToolkitTab.HOME -> DashboardScreen(
                textureCount = textures.size,
                onOpenTextures = { selectedTab = ToolkitTab.TEXTURES },
                onOpenPerformance = { selectedTab = ToolkitTab.PERFORMANCE },
                modifier = Modifier.padding(innerPadding)
            )
            ToolkitTab.TEXTURES -> TextureLabScreen(
                textures = textures,
                selectedIds = selectedIds,
                isBusy = isBusy,
                onImport = {
                    importLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp"))
                },
                onExport = {
                    exportLauncher.launch("oot-ai-toolkit-textures.zip")
                },
                onToggleSelection = { id, selected ->
                    selectedIds = if (selected) selectedIds + id else selectedIds - id
                },
                modifier = Modifier.padding(innerPadding)
            )
            ToolkitTab.PERFORMANCE -> PerformanceScreen(
                modifier = Modifier.padding(innerPadding)
            )
            ToolkitTab.SETTINGS -> SettingsScreen(
                textureCount = textures.size,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
