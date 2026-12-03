package com.ysandro.ootaitoolkit.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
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
import com.ysandro.ootaitoolkit.data.ai.RealEsrganModelManager
import com.ysandro.ootaitoolkit.data.texture.TextureItem
import com.ysandro.ootaitoolkit.data.texture.TextureRepository
import com.ysandro.ootaitoolkit.domain.ai.RealEsrganEnhancementEngine
import com.ysandro.ootaitoolkit.ui.screens.DashboardScreen
import com.ysandro.ootaitoolkit.ui.screens.PerformanceScreen
import com.ysandro.ootaitoolkit.ui.screens.SettingsScreen
import com.ysandro.ootaitoolkit.ui.screens.TextureLabScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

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
    var modelReady by remember { mutableStateOf(false) }
    var exportTitleId by remember { mutableStateOf("0004000000033500") }

    LaunchedEffect(repository) {
        textures = withContext(Dispatchers.IO) { repository.listStored() }
        modelReady = withContext(Dispatchers.IO) { RealEsrganModelManager.isInstalled(context) }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isBusy = true
                try {
                    val report = withContext(Dispatchers.IO) { repository.importUris(uris) }
                    textures = withContext(Dispatchers.IO) { repository.listStored() }
                    selectedIds = textures.filter { !it.isEnhanced }.map { it.id }.toSet()
                    snackbarHostState.showSnackbar(
                        "Importadas: ${report.importedCount} · Omitidas: ${report.skippedCount}. Nombres conservados."
                    )
                } catch (error: Exception) {
                    snackbarHostState.showSnackbar(error.message ?: "No se pudieron importar los archivos")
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
                        repository.exportCitraZip(destination, selected, exportTitleId)
                    }
                    snackbarHostState.showSnackbar("Paquete ZIP de Citra creado correctamente")
                } catch (error: Exception) {
                    snackbarHostState.showSnackbar(error.message ?: "No se pudo exportar el paquete")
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
                modelReady = modelReady,
                onImport = {
                    importLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp"))
                },
                onDownloadAi = {
                    scope.launch {
                        isBusy = true
                        try {
                            RealEsrganModelManager.download(context)
                            modelReady = true
                            snackbarHostState.showSnackbar("Modelo Real-ESRGAN verificado e instalado")
                        } catch (error: Exception) {
                            snackbarHostState.showSnackbar(
                                error.message ?: "No se pudo instalar el modelo de IA"
                            )
                        } finally {
                            isBusy = false
                        }
                    }
                },
                onEnhanceSelected = {
                    scope.launch {
                        val selectedOriginals = textures.filter {
                            it.id in selectedIds && !it.isEnhanced &&
                                it.file.extension.lowercase(Locale.ROOT) == "png"
                        }
                        if (selectedOriginals.isEmpty()) {
                            snackbarHostState.showSnackbar("Selecciona al menos una textura PNG original")
                        } else {
                            isBusy = true
                            try {
                                val outputIds = selectedOriginals.map {
                                    repository.enhancedDestinationFor(it).absolutePath
                                }
                                val result = withContext(Dispatchers.Default) {
                                    val engine = RealEsrganEnhancementEngine(
                                        RealEsrganModelManager.modelFile(context)
                                    )
                                    var completed = 0
                                    var failed = 0
                                    selectedOriginals.forEach { texture ->
                                        runCatching {
                                            engine.enhance(
                                                texture.file,
                                                repository.enhancedDestinationFor(texture)
                                            )
                                        }.onSuccess {
                                            completed++
                                        }.onFailure {
                                            failed++
                                        }
                                    }
                                    completed to failed
                                }
                                textures = withContext(Dispatchers.IO) { repository.listStored() }
                                selectedIds = outputIds.filter { path ->
                                    textures.any { it.id == path && it.isEnhanced }
                                }.toSet()
                                snackbarHostState.showSnackbar(
                                    "Mejoradas: ${result.first} · Fallidas: ${result.second}. Los originales siguen intactos."
                                )
                            } catch (error: Exception) {
                                snackbarHostState.showSnackbar(
                                    error.message ?: "No se pudo procesar la seleccion"
                                )
                            } finally {
                                isBusy = false
                            }
                        }
                    }
                },
                onExport = { titleId ->
                    exportTitleId = titleId
                    exportLauncher.launch("oot-ai-toolkit-citra-textures.zip")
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
