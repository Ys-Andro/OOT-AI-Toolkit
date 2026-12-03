package com.ysandro.ootaitoolkit.domain.texture

import android.graphics.BitmapFactory
import java.io.File

data class ImageDimensions(
    val width: Int,
    val height: Int
)

object ImageMetadataReader {
    fun readDimensions(file: File): ImageDimensions {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(file.absolutePath, options)

        return ImageDimensions(
            width = options.outWidth.coerceAtLeast(0),
            height = options.outHeight.coerceAtLeast(0)
        )
    }
}
