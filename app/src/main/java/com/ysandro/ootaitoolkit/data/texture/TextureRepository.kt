package com.ysandro.ootaitoolkit.data.texture

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.ysandro.ootaitoolkit.domain.texture.FileNameSanitizer
import com.ysandro.ootaitoolkit.domain.texture.ImageMetadataReader
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class TextureRepository(private val context: Context) {
    private val textureDirectory: File
        get() = File(context.filesDir, "textures/originals").apply { mkdirs() }

    fun listStored(): List<TextureItem> {
        return textureDirectory.listFiles()
            .orEmpty()
            .filter { it.isFile && extensionOf(it.name) in SUPPORTED_EXTENSIONS }
            .sortedByDescending { it.lastModified() }
            .mapNotNull { file ->
                runCatching { toTextureItem(file) }.getOrNull()
            }
    }

    fun importUris(uris: List<Uri>): ImportReport {
        var imported = 0
        var skipped = 0

        uris.forEach { uri ->
            var destination: File? = null
            try {
                val displayName = queryDisplayName(uri) ?: "texture.png"
                val extension = extensionOf(displayName)
                if (extension !in SUPPORTED_EXTENSIONS) {
                    skipped++
                    return@forEach
                }

                val safeName = FileNameSanitizer.sanitize(displayName)
                val outputFile = File(
                    textureDirectory,
                    "${UUID.randomUUID().toString().take(8)}_$safeName"
                )
                destination = outputFile

                val input = context.contentResolver.openInputStream(uri)
                    ?: throw IOException("No se pudo abrir el archivo seleccionado")

                var copiedBytes = 0L
                input.use { source ->
                    FileOutputStream(outputFile).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = source.read(buffer)
                            if (read < 0) break
                            copiedBytes += read
                            if (copiedBytes > MAX_FILE_SIZE_BYTES) {
                                throw IOException("El archivo supera el limite de 64 MB")
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }

                if (copiedBytes == 0L) {
                    throw IOException("El archivo esta vacio")
                }

                val dimensions = ImageMetadataReader.readDimensions(outputFile)
                if (dimensions.width <= 0 || dimensions.height <= 0) {
                    throw IOException("El archivo no contiene una imagen valida")
                }

                imported++
            } catch (_: Exception) {
                destination?.delete()
                skipped++
            }
        }

        return ImportReport(importedCount = imported, skippedCount = skipped)
    }

    fun exportZip(destinationUri: Uri, selectedItems: List<TextureItem>) {
        if (selectedItems.isEmpty()) {
            throw IOException("No hay texturas seleccionadas")
        }

        val output = context.contentResolver.openOutputStream(destinationUri)
            ?: throw IOException("No se pudo crear el archivo de destino")

        output.use { stream ->
            ZipOutputStream(stream).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write(buildManifest(selectedItems).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                selectedItems.forEach { item ->
                    if (!item.file.isFile || !item.file.canonicalPath.startsWith(
                            textureDirectory.canonicalPath + File.separator
                        )
                    ) {
                        throw IOException("Se encontro un archivo fuera de la biblioteca")
                    }
                    zip.putNextEntry(ZipEntry("textures/${item.file.name}"))
                    item.file.inputStream().use { input ->
                        input.copyTo(zip)
                    }
                    zip.closeEntry()
                }
            }
        }
    }

    private fun toTextureItem(file: File): TextureItem {
        val dimensions = ImageMetadataReader.readDimensions(file)
        return TextureItem(
            id = file.absolutePath,
            file = file,
            width = dimensions.width,
            height = dimensions.height,
            sizeBytes = file.length(),
            mimeType = mimeTypeFor(file)
        )
    }

    private fun queryDisplayName(uri: Uri): String? {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) return cursor.getString(index)
            }
        }
        return uri.lastPathSegment
    }

    private fun buildManifest(items: List<TextureItem>): String {
        val textureArray = JSONArray()
        items.forEach { item ->
            textureArray.put(
                JSONObject()
                    .put("file", item.file.name)
                    .put("width", item.width)
                    .put("height", item.height)
                    .put("sizeBytes", item.sizeBytes)
                    .put("mimeType", item.mimeType)
            )
        }

        return JSONObject()
            .put("name", "OOT AI Toolkit texture bundle")
            .put("formatVersion", 1)
            .put(
                "note",
                "Portable work archive. This is not a verified Citra installation package."
            )
            .put("textures", textureArray)
            .toString(2)
    }

    private fun extensionOf(name: String): String {
        return name.substringAfterLast('.', "").lowercase()
    }

    private fun mimeTypeFor(file: File): String {
        return when (extensionOf(file.name)) {
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            else -> "application/octet-stream"
        }
    }

    companion object {
        private val SUPPORTED_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp")
        private const val MAX_FILE_SIZE_BYTES = 64L * 1024L * 1024L
    }
}
