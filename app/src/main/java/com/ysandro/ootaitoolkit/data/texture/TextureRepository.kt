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
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class TextureRepository(private val context: Context) {
    private val textureDirectory: File
        get() = File(context.filesDir, "textures/originals").apply { mkdirs() }

    private val enhancedDirectory: File
        get() = File(context.filesDir, "textures/enhanced").apply { mkdirs() }

    fun enhancedDestinationFor(item: TextureItem): File {
        require(!item.isEnhanced) { "Selecciona la imagen original, no una salida procesada." }
        require(item.file.canonicalPath.startsWith(textureDirectory.canonicalPath + File.separator)) {
            "La imagen no pertenece a la biblioteca original."
        }
        require(extensionOf(item.file.name) == "png") {
            "Para conservar el identificador de Citra, el archivo original debe ser PNG."
        }
        return File(enhancedDirectory, item.file.nameWithoutExtension + ".png")
    }

    fun listStored(): List<TextureItem> {
        val originals = textureDirectory.listFiles()
            .orEmpty()
            .filter { it.isFile && extensionOf(it.name) in SUPPORTED_EXTENSIONS }
            .mapNotNull { file -> runCatching { toTextureItem(file, false) }.getOrNull() }
        val enhanced = enhancedDirectory.listFiles()
            .orEmpty()
            .filter { it.isFile && extensionOf(it.name) == "png" }
            .mapNotNull { file -> runCatching { toTextureItem(file, true) }.getOrNull() }
        return (enhanced + originals).sortedByDescending { it.file.lastModified() }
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
                val outputFile = File(textureDirectory, safeName)
                if (outputFile.exists()) {
                    skipped++
                    return@forEach
                }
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

                if (copiedBytes == 0L) throw IOException("El archivo esta vacio")
                val dimensions = ImageMetadataReader.readDimensions(outputFile)
                if (dimensions.width <= 0 || dimensions.height <= 0) {
                    throw IOException("El archivo no contiene una imagen valida")
                }
                if (hasDuplicateContent(outputFile)) {
                    outputFile.delete()
                    destination = null
                    skipped++
                    return@forEach
                }
                imported++
            } catch (_: Exception) {
                destination?.delete()
                skipped++
            }
        }
        return ImportReport(importedCount = imported, skippedCount = skipped)
    }

    fun exportCitraZip(destinationUri: Uri, selectedItems: List<TextureItem>, titleId: String) {
        if (!TITLE_ID_REGEX.matches(titleId)) {
            throw IOException("El Title ID debe contener exactamente 16 caracteres hexadecimales.")
        }
        if (selectedItems.isEmpty()) throw IOException("No hay texturas seleccionadas.")
        if (selectedItems.any { extensionOf(it.file.name) != "png" }) {
            throw IOException("Citra requiere texturas PNG en este flujo. Selecciona archivos PNG.")
        }
        if (selectedItems.map { it.file.name.lowercase() }.distinct().size != selectedItems.size) {
            throw IOException("Hay archivos con el mismo nombre. Selecciona solo una version de cada textura.")
        }

        val output = context.contentResolver.openOutputStream(destinationUri)
            ?: throw IOException("No se pudo crear el archivo de destino")
        output.use { stream ->
            ZipOutputStream(stream).use { zip ->
                zip.putNextEntry(ZipEntry("oot-ai-toolkit-manifest.json"))
                zip.write(buildManifest(selectedItems, titleId).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                selectedItems.forEach { texture ->
                    val allowedDirectory = if (texture.isEnhanced) enhancedDirectory else textureDirectory
                    if (!texture.file.isFile || !texture.file.canonicalPath.startsWith(
                            allowedDirectory.canonicalPath + File.separator
                        )
                    ) {
                        throw IOException("Se encontro un archivo fuera de la biblioteca.")
                    }
                    zip.putNextEntry(ZipEntry("load/textures/$titleId/${texture.file.name}"))
                    texture.file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }

                zip.putNextEntry(ZipEntry("LEEME.txt"))
                zip.write(
                    ("Extrae el contenido de este ZIP dentro de la carpeta de usuario de Citra MMJ.\n" +
                        "La ruta final debe ser load/textures/$titleId/\n" +
                        "Activa Use Custom Textures en los ajustes graficos del emulador.\n" +
                        "Los nombres deben coincidir con los nombres de las texturas originales volcadas por Citra.\n" +
                        "Android no permite que esta aplicacion escriba directamente en la carpeta privada de Citra MMJ.\n")
                        .toByteArray(Charsets.UTF_8)
                )
                zip.closeEntry()
            }
        }
    }

    private fun toTextureItem(file: File, enhanced: Boolean): TextureItem {
        val dimensions = ImageMetadataReader.readDimensions(file)
        return TextureItem(
            id = file.absolutePath,
            file = file,
            width = dimensions.width,
            height = dimensions.height,
            sizeBytes = file.length(),
            mimeType = mimeTypeFor(file),
            isEnhanced = enhanced
        )
    }

    private fun queryDisplayName(uri: Uri): String? {
        context.contentResolver.query(
            uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) return cursor.getString(index)
            }
        }
        return uri.lastPathSegment
    }

    private fun hasDuplicateContent(candidate: File): Boolean {
        val digest = sha256(candidate)
        return textureDirectory.listFiles().orEmpty()
            .filter { it.isFile && it != candidate }
            .any { existing -> runCatching { sha256(existing) == digest }.getOrDefault(false) }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun buildManifest(items: List<TextureItem>, titleId: String): String {
        val textureArray = JSONArray()
        items.forEach { texture ->
            textureArray.put(
                JSONObject()
                    .put("file", texture.file.name)
                    .put("width", texture.width)
                    .put("height", texture.height)
                    .put("sizeBytes", texture.sizeBytes)
                    .put("mimeType", texture.mimeType)
                    .put("enhanced", texture.isEnhanced)
            )
        }
        return JSONObject()
            .put("name", "OOT AI Toolkit texture bundle")
            .put("formatVersion", 2)
            .put("emulator", "Citra MMJ")
            .put("titleId", titleId)
            .put("texturePath", "load/textures/$titleId/")
            .put("note", "The source texture filenames are preserved for texture hash matching.")
            .put("textures", textureArray)
            .toString(2)
    }

    private fun extensionOf(name: String): String = name.substringAfterLast('.', "").lowercase()

    private fun mimeTypeFor(file: File): String = when (extensionOf(file.name)) {
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        else -> "application/octet-stream"
    }

    companion object {
        private val SUPPORTED_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp")
        private val TITLE_ID_REGEX = Regex("^[0-9a-fA-F]{16}$")
        private const val MAX_FILE_SIZE_BYTES = 64L * 1024L * 1024L
    }
}
