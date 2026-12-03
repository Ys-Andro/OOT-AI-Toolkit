package com.ysandro.ootaitoolkit.domain.ai

import java.io.File

enum class UpscaleFactor(val multiplier: Int) {
    TWO_X(2),
    FOUR_X(4)
}

data class EnhancementCapability(
    val available: Boolean,
    val message: String
)

data class EnhancementResult(
    val outputFile: File,
    val factor: UpscaleFactor
)

/**
 * Contract for a future on-device or desktop-assisted super-resolution backend.
 * Version 0.1 intentionally ships without a model implementation.
 */
interface TextureEnhancementEngine {
    fun capability(): EnhancementCapability

    suspend fun enhance(
        source: File,
        destination: File,
        factor: UpscaleFactor
    ): EnhancementResult
}

class ModelNotConfiguredEngine : TextureEnhancementEngine {
    override fun capability() = EnhancementCapability(
        available = false,
        message = "El motor de superresolucion IA aun no tiene un modelo integrado."
    )

    override suspend fun enhance(
        source: File,
        destination: File,
        factor: UpscaleFactor
    ): EnhancementResult {
        throw IllegalStateException(capability().message)
    }
}
