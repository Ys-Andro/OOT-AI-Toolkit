package com.ysandro.ootaitoolkit.data.ai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object RealEsrganModelManager {
    const val MODEL_SIZE_LABEL = "18.4 MB"
    private const val MODEL_URL =
        "https://huggingface.co/mhmtaufiq/realesrgan-onnx/resolve/main/RealESRGAN_x4plus_anime_6B.onnx"
    private const val EXPECTED_SHA256 =
        "82f458db35dd94f2200f9a32fd0232c581da861c1b2e5c956d5574b0e9c5aea2"
    private const val MAX_MODEL_BYTES = 32L * 1024L * 1024L

    fun modelFile(context: Context): File {
        return File(context.filesDir, "models/realesrgan-anime-6b.onnx")
    }

    fun isInstalled(context: Context): Boolean {
        val file = modelFile(context)
        return file.isFile && runCatching { sha256(file) == EXPECTED_SHA256 }.getOrDefault(false)
    }

    suspend fun download(context: Context): File = withContext(Dispatchers.IO) {
        val target = modelFile(context)
        if (target.isFile && sha256(target) == EXPECTED_SHA256) return@withContext target

        target.parentFile?.mkdirs()
        val temporary = File(target.parentFile, target.name + ".download")
        val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "OOT-AI-Toolkit-Android")
        }

        try {
            connection.connect()
            val status = connection.responseCode
            if (status !in 200..299) {
                throw IllegalStateException("No se pudo descargar el modelo (HTTP $status)")
            }

            var totalBytes = 0L
            connection.inputStream.use { input ->
                FileOutputStream(temporary).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        totalBytes += count
                        if (totalBytes > MAX_MODEL_BYTES) {
                            throw IllegalStateException("El archivo del modelo supera el limite permitido")
                        }
                        output.write(buffer, 0, count)
                    }
                }
            }

            if (sha256(temporary) != EXPECTED_SHA256) {
                throw IllegalStateException("La verificacion SHA-256 del modelo no coincide")
            }
            if (target.exists() && !target.delete()) {
                throw IllegalStateException("No se pudo reemplazar el modelo anterior")
            }
            if (!temporary.renameTo(target)) {
                throw IllegalStateException("No se pudo guardar el modelo descargado")
            }
            target
        } catch (error: Exception) {
            temporary.delete()
            throw error
        } finally {
            connection.disconnect()
        }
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
}
