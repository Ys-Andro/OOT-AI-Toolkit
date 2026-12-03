package com.ysandro.ootaitoolkit.data.texture

import java.io.File

data class TextureItem(
    val id: String,
    val file: File,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val mimeType: String,
    val isEnhanced: Boolean = false
)

data class ImportReport(
    val importedCount: Int,
    val skippedCount: Int
)
