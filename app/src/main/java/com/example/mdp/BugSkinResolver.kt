package com.example.mdp

data class ResolvedBugSkin(
    val color: Int,
    val sizeMultiplier: Float,
    val texture: BugTexture,
    val mood: BugMood,
    val customEnabled: Boolean
)

object BugSkinResolver {

    fun resolve(
        bugType: BugType,
        preset: BugSkinPreset
    ): ResolvedBugSkin {

        if (bugType == BugType.GOLDEN) {

            return ResolvedBugSkin(
                color =
                    BugSkinPreset.DEFAULT.color,

                sizeMultiplier =
                    1f,

                texture =
                    BugTexture.ORIGINAL,

                mood =
                    BugMood.GOOD,

                customEnabled =
                    false
            )
        }

        return ResolvedBugSkin(
            color =
                preset.color,

            sizeMultiplier =
                preset.sizeMultiplier.coerceIn(
                    BugSkinPreset.MIN_SIZE_MULTIPLIER,
                    BugSkinPreset.MAX_SIZE_MULTIPLIER
                ),

            texture =
                preset.texture,

            mood =
                preset.mood,

            customEnabled =
                preset != BugSkinPreset.DEFAULT
        )
    }
}