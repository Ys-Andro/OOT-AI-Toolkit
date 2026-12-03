package com.ysandro.ootaitoolkit.domain.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * CPU-backed Real-ESRGAN x4 inference for RGB NCHW float ONNX models.
 * Images are processed in overlapping tiles to cap temporary tensor memory.
 */
class RealEsrganEnhancementEngine(private val modelFile: File) {
    fun enhance(sourceFile: File, destinationFile: File): File {
        check(modelFile.isFile) { "Primero descarga el modelo de IA." }
        val source = BitmapFactory.decodeFile(sourceFile.absolutePath)
            ?: throw IllegalArgumentException("No se pudo decodificar la imagen original.")

        try {
            require(source.width > 0 && source.height > 0)
            require(source.width.toLong() * source.height.toLong() <= MAX_SOURCE_PIXELS) {
                "La imagen supera 512 x 512 pixeles. Usa una textura mas pequena."
            }
            require(source.config == Bitmap.Config.ARGB_8888 || source.config == Bitmap.Config.RGB_565) {
                "Formato de imagen no compatible."
            }

            val environment = OrtEnvironment.getEnvironment()
            val options = OrtSession.SessionOptions()
            try {
                options.setIntraOpNumThreads(2)
                options.setInterOpNumThreads(1)
                val session = environment.createSession(modelFile.absolutePath, options)
                try {
                    val inputEntry = session.inputInfo.entries.firstOrNull()
                        ?: throw IllegalStateException("El modelo no tiene entrada.")
                    val outputEntry = session.outputInfo.entries.firstOrNull()
                        ?: throw IllegalStateException("El modelo no tiene salida.")
                    val inputInfo = inputEntry.value.info as? TensorInfo
                        ?: throw IllegalStateException("La entrada del modelo no es un tensor.")
                    val inputShape = inputInfo.shape
                    require(inputShape.size == 4 && inputShape[1] == 3L) {
                        "Modelo incompatible: se requiere entrada RGB NCHW [1,3,H,W]."
                    }
                    require(inputShape[0] == 1L && inputShape[2] <= 0L && inputShape[3] <= 0L) {
                        "Modelo incompatible: se requiere lote 1 y dimensiones dinamicas."
                    }

                    val output = runTiledInference(
                        environment = environment,
                        session = session,
                        inputName = inputEntry.key,
                        outputName = outputEntry.key,
                        source = source
                    )
                    destinationFile.parentFile?.mkdirs()
                    FileOutputStream(destinationFile).use { stream ->
                        if (!output.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                            throw IllegalStateException("No se pudo guardar la imagen mejorada.")
                        }
                        stream.flush()
                    }
                    output.recycle()
                    return destinationFile
                } finally {
                    session.close()
                }
            } finally {
                options.close()
            }
        } finally {
            source.recycle()
        }
    }

    private fun runTiledInference(
        environment: OrtEnvironment,
        session: OrtSession,
        inputName: String,
        outputName: String,
        source: Bitmap
    ): Bitmap {
        val scale = 4
        val outputWidth = source.width * scale
        val outputHeight = source.height * scale
        val resultBitmap = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
        val alphaBitmap = Bitmap.createScaledBitmap(source, outputWidth, outputHeight, true)
        val tileSize = 96
        val overlap = 12

        try {
            var top = 0
            while (top < source.height) {
                val coreHeight = minOf(tileSize, source.height - top)
                var left = 0
                while (left < source.width) {
                    val coreWidth = minOf(tileSize, source.width - left)
                    val tileLeft = maxOf(0, left - overlap)
                    val tileTop = maxOf(0, top - overlap)
                    val tileRight = minOf(source.width, left + coreWidth + overlap)
                    val tileBottom = minOf(source.height, top + coreHeight + overlap)
                    val tileWidth = tileRight - tileLeft
                    val tileHeight = tileBottom - tileTop

                    val pixels = IntArray(tileWidth * tileHeight)
                    source.getPixels(pixels, 0, tileWidth, tileLeft, tileTop, tileWidth, tileHeight)
                    val tensorData = ByteBuffer
                        .allocateDirect(tileWidth * tileHeight * 3 * Float.SIZE_BYTES)
                        .order(ByteOrder.nativeOrder())
                        .asFloatBuffer()

                    val planeSize = tileWidth * tileHeight
                    for (index in pixels.indices) {
                        val pixel = pixels[index]
                        tensorData.put(index, Color.red(pixel) / 255f)
                        tensorData.put(planeSize + index, Color.green(pixel) / 255f)
                        tensorData.put(planeSize * 2 + index, Color.blue(pixel) / 255f)
                    }
                    tensorData.position(0)

                    val inputTensor = OnnxTensor.createTensor(
                        environment,
                        tensorData,
                        longArrayOf(1, 3, tileHeight.toLong(), tileWidth.toLong())
                    )
                    val inference = session.run(mapOf(inputName to inputTensor), setOf(outputName))
                    try {
                        val outputTensor = inference.get(outputName).orElseThrow {
                            IllegalStateException("El modelo no devolvio la salida esperada.")
                        } as? OnnxTensor ?: throw IllegalStateException("La salida del modelo no es un tensor.")
                        val outputShape = outputTensor.info.shape
                        require(outputShape.size == 4 && outputShape[1] == 3L) {
                            "Salida del modelo incompatible: se requiere RGB NCHW."
                        }
                        val modelHeight = outputShape[2].toInt()
                        val modelWidth = outputShape[3].toInt()
                        require(modelWidth == tileWidth * scale && modelHeight == tileHeight * scale) {
                            "El modelo no produce una salida de escala 4x."
                        }
                        val values = outputTensor.floatBuffer
                            ?: throw IllegalStateException("La salida del modelo no contiene valores float.")

                        val cropX = (left - tileLeft) * scale
                        val cropY = (top - tileTop) * scale
                        val alphaRow = IntArray(coreWidth * scale)
                        val outputRow = IntArray(coreWidth * scale)
                        val outPlane = modelWidth * modelHeight

                        for (row in 0 until coreHeight * scale) {
                            val globalY = top * scale + row
                            alphaBitmap.getPixels(
                                alphaRow, 0, coreWidth * scale,
                                left * scale, globalY, coreWidth * scale, 1
                            )
                            for (column in 0 until coreWidth * scale) {
                                val modelIndex = (cropY + row) * modelWidth + cropX + column
                                val red = (values.get(modelIndex).coerceIn(0f, 1f) * 255f).toInt()
                                val green = (values.get(outPlane + modelIndex).coerceIn(0f, 1f) * 255f).toInt()
                                val blue = (values.get(outPlane * 2 + modelIndex).coerceIn(0f, 1f) * 255f).toInt()
                                outputRow[column] = Color.argb(
                                    Color.alpha(alphaRow[column]), red, green, blue
                                )
                            }
                            resultBitmap.setPixels(
                                outputRow, 0, coreWidth * scale,
                                left * scale, globalY, coreWidth * scale, 1
                            )
                        }
                    } finally {
                        inference.close()
                        inputTensor.close()
                    }
                    left += coreWidth
                }
                top += coreHeight
            }
            return resultBitmap
        } catch (error: Exception) {
            resultBitmap.recycle()
            throw error
        } finally {
            alphaBitmap.recycle()
        }
    }

    companion object {
        private const val MAX_SOURCE_PIXELS = 512L * 512L
    }
}
