package com.example.mdp.test

import com.example.mdp.BugSkinPreset

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BugSkinResolverTest {


    @Test
    fun normalBugUsesSelectedPreset() {

        val preset =
            BugSkinPreset(

                name =
                    "Красные злые",

                color =
                    0xFFFF0000.toInt(),

                sizeMultiplier =
                    1.3f,

                texture =
                    BugTexture.GRADIENT,

                mood =
                    BugMood.EVIL
            )


        val result =
            BugSkinResolver.resolve(
                BugType.NORMAL,
                preset
            )


        assertTrue(
            result.customEnabled
        )


        assertEquals(
            preset.color,
            result.color
        )


        assertEquals(
            1.3f,
            result.sizeMultiplier,
            0.001f
        )


        assertEquals(
            BugTexture.GRADIENT,
            result.texture
        )


        assertEquals(
            BugMood.EVIL,
            result.mood
        )
    }


    @Test
    fun sizeMultiplierIsClamped() {

        val preset =
            BugSkinPreset(

                name =
                    "Слишком большой",

                color =
                    0xFFFFFFFF.toInt(),

                sizeMultiplier =
                    5f,

                texture =
                    BugTexture.TINT,

                mood =
                    BugMood.GOOD
            )


        val result =
            BugSkinResolver.resolve(
                BugType.FAST,
                preset
            )


        assertEquals(

            BugSkinPreset
                .MAX_SIZE_MULTIPLIER,

            result.sizeMultiplier,

            0.001f
        )
    }


    @Test
    fun goldenBugIgnoresCustomPreset() {

        val preset =
            BugSkinPreset(

                name =
                    "Красные злые",

                color =
                    0xFFFF0000.toInt(),

                sizeMultiplier =
                    1.5f,

                texture =
                    BugTexture.GRADIENT,

                mood =
                    BugMood.EVIL
            )


        val result =
            BugSkinResolver.resolve(
                BugType.GOLDEN,
                preset
            )


        assertFalse(
            result.customEnabled
        )


        assertEquals(
            1f,
            result.sizeMultiplier,
            0.001f
        )


        assertEquals(
            BugTexture.ORIGINAL,
            result.texture
        )


        assertEquals(
            BugMood.GOOD,
            result.mood
        )
    }
}