package com.ysandro.ootaitoolkit.domain.texture

import org.junit.Assert.assertEquals
import org.junit.Test

class FileNameSanitizerTest {
    @Test
    fun removesPathAndUnsupportedCharacters() {
        assertEquals(
            "stone_wall.png",
            FileNameSanitizer.sanitize("../stone wall.png")
        )
    }

    @Test
    fun returnsFallbackForBlankName() {
        assertEquals(
            "texture.png",
            FileNameSanitizer.sanitize("///")
        )
    }
}
