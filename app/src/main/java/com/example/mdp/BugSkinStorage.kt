package com.example.mdp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class BugSkinStorage(
    context: Context
) {

    private val preferences =
        context.getSharedPreferences(
            "bug_skin_presets",
            Context.MODE_PRIVATE
        )

    fun getPresets(): List<BugSkinPreset> {

        val result =
            mutableListOf(
                BugSkinPreset.DEFAULT
            )

        val raw =
            preferences.getString(
                KEY_PRESETS,
                "[]"
            ) ?: "[]"

        runCatching {

            val array =
                JSONArray(raw)

            for (
            index in
            0 until array.length()
            ) {

                val item =
                    array.getJSONObject(
                        index
                    )

                result.add(
                    item.toPreset()
                )
            }
        }

        return result.distinctBy {
            it.name
        }
    }

    fun savePreset(
        preset: BugSkinPreset
    ) {

        if (
            preset.name.isBlank() ||
            preset.name ==
            BugSkinPreset.DEFAULT.name
        ) {
            return
        }

        val updated =
            getPresets()
                .filter {
                    it.name !=
                            BugSkinPreset.DEFAULT.name
                }
                .filter {
                    it.name !=
                            preset.name
                }
                .plus(
                    preset
                )

        saveCustomPresets(
            updated
        )
    }

    fun deletePreset(
        name: String
    ): Boolean {

        if (
            name ==
            BugSkinPreset.DEFAULT.name
        ) {
            return false
        }

        val updated =
            getPresets()
                .filter {
                    it.name !=
                            BugSkinPreset.DEFAULT.name
                }
                .filter {
                    it.name != name
                }

        saveCustomPresets(
            updated
        )

        val activeName =
            preferences.getString(
                KEY_ACTIVE_PRESET,
                BugSkinPreset.DEFAULT.name
            )

        if (activeName == name) {

            setActivePreset(
                BugSkinPreset.DEFAULT.name
            )
        }

        return true
    }

    fun setActivePreset(
        name: String
    ) {

        val preset =
            getPresets()
                .firstOrNull {
                    it.name == name
                }
                ?: BugSkinPreset.DEFAULT

        preferences.edit()
            .putString(
                KEY_ACTIVE_PRESET,
                preset.name
            )
            .apply()
    }

    fun getActivePreset():
            BugSkinPreset {

        val activeName =
            preferences.getString(
                KEY_ACTIVE_PRESET,
                BugSkinPreset.DEFAULT.name
            )
                ?: BugSkinPreset.DEFAULT.name

        return getPresets()
            .firstOrNull {
                it.name == activeName
            }
            ?: BugSkinPreset.DEFAULT
    }

    private fun saveCustomPresets(
        presets: List<BugSkinPreset>
    ) {

        val array =
            JSONArray()

        presets.forEach { preset ->

            array.put(
                preset.toJson()
            )
        }

        preferences.edit()
            .putString(
                KEY_PRESETS,
                array.toString()
            )
            .apply()
    }

    private fun BugSkinPreset.toJson():
            JSONObject {

        return JSONObject()
            .put(
                "name",
                name
            )
            .put(
                "color",
                color
            )
            .put(
                "sizeMultiplier",
                sizeMultiplier.toDouble()
            )
            .put(
                "texture",
                texture.name
            )
            .put(
                "mood",
                mood.name
            )
    }

    private fun JSONObject.toPreset():
            BugSkinPreset {

        return BugSkinPreset(

            name =
                optString(
                    "name",
                    "Скин"
                ),

            color =
                optInt(
                    "color",
                    BugSkinPreset.DEFAULT.color
                ),

            sizeMultiplier =
                optDouble(
                    "sizeMultiplier",
                    1.0
                ).toFloat(),

            texture =
                runCatching {

                    BugTexture.valueOf(
                        optString(
                            "texture",
                            BugTexture.ORIGINAL.name
                        )
                    )

                }.getOrDefault(
                    BugTexture.ORIGINAL
                ),

            mood =
                runCatching {

                    BugMood.valueOf(
                        optString(
                            "mood",
                            BugMood.GOOD.name
                        )
                    )

                }.getOrDefault(
                    BugMood.GOOD
                )
        )
    }

    companion object {

        private const val KEY_PRESETS =
            "presets"

        private const val KEY_ACTIVE_PRESET =
            "active_preset"
    }
}