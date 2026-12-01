package com.example.mdp

enum class BugTexture {
    ORIGINAL,
    TINT,
    GRADIENT
}

enum class BugMood {
    GOOD,
    EVIL
}

data class BugSkinPreset(
    val name: String,
    val color: Int,
    val sizeMultiplier: Float,
    val texture: BugTexture,
    val mood: BugMood
) {

    companion object {

        const val MIN_SIZE_MULTIPLIER =
            0.5f

        const val MAX_SIZE_MULTIPLIER =
            1.5f

        val DEFAULT =
            BugSkinPreset(
                name = "По умолчанию",

                color =
                    0xFF795548.toInt(),

                sizeMultiplier =
                    1f,

                texture =
                    BugTexture.ORIGINAL,

                mood =
                    BugMood.GOOD
            )
    }
}

