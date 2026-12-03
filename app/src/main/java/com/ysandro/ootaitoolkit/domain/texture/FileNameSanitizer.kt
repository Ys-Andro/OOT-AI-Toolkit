package com.ysandro.ootaitoolkit.domain.texture

object FileNameSanitizer {
    fun sanitize(fileName: String): String {
        val leafName = fileName.substringAfterLast('/').substringAfterLast('\\')
        val cleaned = leafName
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.', '_')

        return cleaned.ifBlank { "texture.png" }
    }
}
