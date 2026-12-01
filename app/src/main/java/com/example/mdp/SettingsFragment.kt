package com.example.mdp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class SettingsFragment :
    Fragment(R.layout.fragment_settings) {

    private lateinit var storage:
            GameSettingsStorage

    private lateinit var skinStorage:
            BugSkinStorage

    private lateinit var editSkinName:
            EditText

    private lateinit var seekSkinRed:
            SeekBar

    private lateinit var seekSkinGreen:
            SeekBar

    private lateinit var seekSkinBlue:
            SeekBar

    private lateinit var seekSkinSize:
            SeekBar

    private lateinit var spinnerSkinTexture:
            Spinner

    private lateinit var spinnerSkinMood:
            Spinner

    private lateinit var spinnerSavedSkins:
            Spinner

    private lateinit var viewSkinColorPreview:
            View

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(
            view,
            savedInstanceState
        )

        storage =
            GameSettingsStorage(
                requireContext()
            )

        skinStorage =
            BugSkinStorage(
                requireContext()
            )

        setupGameSettings(view)

        setupSkinEditor(view)
    }

    private fun setupGameSettings(
        view: View
    ) {

        val seekGameSpeed =
            view.findViewById<SeekBar>(
                R.id.seekGameSpeed
            )

        val textGameSpeed =
            view.findViewById<TextView>(
                R.id.textGameSpeed
            )

        val seekMaxBugs =
            view.findViewById<SeekBar>(
                R.id.seekMaxBugs
            )

        val textMaxBugs =
            view.findViewById<TextView>(
                R.id.textMaxBugs
            )

        val seekBonusInterval =
            view.findViewById<SeekBar>(
                R.id.seekBonusInterval
            )

        val textBonusInterval =
            view.findViewById<TextView>(
                R.id.textBonusInterval
            )

        val seekRoundDuration =
            view.findViewById<SeekBar>(
                R.id.seekRoundDuration
            )

        val textRoundDuration =
            view.findViewById<TextView>(
                R.id.textRoundDuration
            )

        val savedSettings =
            storage.load()

        seekGameSpeed.progress =
            savedSettings.gameSpeed

        seekMaxBugs.progress =
            savedSettings.maxBugs

        seekBonusInterval.progress =
            savedSettings.bonusInterval

        seekRoundDuration.progress =
            savedSettings.roundDuration

        setupSeekBar(
            seekGameSpeed
        ) { value ->

            textGameSpeed.text =
                "Скорость игры: $value"

            saveSettings(
                gameSpeed = value,

                maxBugs =
                    seekMaxBugs.progress,

                bonusInterval =
                    seekBonusInterval.progress,

                roundDuration =
                    seekRoundDuration.progress
            )
        }

        setupSeekBar(
            seekMaxBugs
        ) { value ->

            textMaxBugs.text =
                "Максимум тараканов: $value"

            saveSettings(
                gameSpeed =
                    seekGameSpeed.progress,

                maxBugs =
                    value,

                bonusInterval =
                    seekBonusInterval.progress,

                roundDuration =
                    seekRoundDuration.progress
            )
        }

        setupSeekBar(
            seekBonusInterval
        ) { value ->

            textBonusInterval.text =
                "Интервал бонусов: $value сек."

            saveSettings(
                gameSpeed =
                    seekGameSpeed.progress,

                maxBugs =
                    seekMaxBugs.progress,

                bonusInterval =
                    value,

                roundDuration =
                    seekRoundDuration.progress
            )
        }

        setupSeekBar(
            seekRoundDuration
        ) { value ->

            textRoundDuration.text =
                "Длительность раунда: $value сек."

            saveSettings(
                gameSpeed =
                    seekGameSpeed.progress,

                maxBugs =
                    seekMaxBugs.progress,

                bonusInterval =
                    seekBonusInterval.progress,

                roundDuration =
                    value
            )
        }
    }

    private fun setupSkinEditor(
        view: View
    ) {

        editSkinName =
            view.findViewById(
                R.id.editSkinName
            )

        seekSkinRed =
            view.findViewById(
                R.id.seekSkinRed
            )

        seekSkinGreen =
            view.findViewById(
                R.id.seekSkinGreen
            )

        seekSkinBlue =
            view.findViewById(
                R.id.seekSkinBlue
            )

        seekSkinSize =
            view.findViewById(
                R.id.seekSkinSize
            )

        spinnerSkinTexture =
            view.findViewById(
                R.id.spinnerSkinTexture
            )

        spinnerSkinMood =
            view.findViewById(
                R.id.spinnerSkinMood
            )

        spinnerSavedSkins =
            view.findViewById(
                R.id.spinnerSavedSkins
            )

        viewSkinColorPreview =
            view.findViewById(
                R.id.viewSkinColorPreview
            )

        val textSkinRed =
            view.findViewById<TextView>(
                R.id.textSkinRed
            )

        val textSkinGreen =
            view.findViewById<TextView>(
                R.id.textSkinGreen
            )

        val textSkinBlue =
            view.findViewById<TextView>(
                R.id.textSkinBlue
            )

        val textSkinSize =
            view.findViewById<TextView>(
                R.id.textSkinSize
            )

        val buttonSaveSkin =
            view.findViewById<Button>(
                R.id.buttonSaveSkin
            )

        val buttonApplySkin =
            view.findViewById<Button>(
                R.id.buttonApplySkin
            )

        val buttonDeleteSkin =
            view.findViewById<Button>(
                R.id.buttonDeleteSkin
            )

        spinnerSkinTexture.adapter =
            ArrayAdapter(
                requireContext(),

                android.R.layout
                    .simple_spinner_item,

                listOf(
                    "Оригинал",
                    "Однотонный",
                    "Градиент"
                )

            ).apply {

                setDropDownViewResource(
                    android.R.layout
                        .simple_spinner_dropdown_item
                )
            }

        spinnerSkinMood.adapter =
            ArrayAdapter(
                requireContext(),

                android.R.layout
                    .simple_spinner_item,

                listOf(
                    "Добрые",
                    "Злые"
                )

            ).apply {

                setDropDownViewResource(
                    android.R.layout
                        .simple_spinner_dropdown_item
                )
            }

        val updateColorPreview = {

            textSkinRed.text =
                "Красный: ${seekSkinRed.progress}"

            textSkinGreen.text =
                "Зелёный: ${seekSkinGreen.progress}"

            textSkinBlue.text =
                "Синий: ${seekSkinBlue.progress}"

            viewSkinColorPreview
                .setBackgroundColor(

                    Color.rgb(
                        seekSkinRed.progress,
                        seekSkinGreen.progress,
                        seekSkinBlue.progress
                    )
                )
        }

        setupSeekBar(
            seekSkinRed
        ) {
            updateColorPreview()
        }

        setupSeekBar(
            seekSkinGreen
        ) {
            updateColorPreview()
        }

        setupSeekBar(
            seekSkinBlue
        ) {
            updateColorPreview()
        }

        setupSeekBar(
            seekSkinSize
        ) { value ->

            textSkinSize.text =
                "Размер жуков: $value%"
        }

        loadPresetIntoEditor(
            skinStorage
                .getActivePreset()
        )

        refreshSavedSkins()

        buttonSaveSkin
            .setOnClickListener {

                val name =
                    editSkinName.text
                        .toString()
                        .trim()

                if (
                    name.isBlank() ||
                    name ==
                    BugSkinPreset.DEFAULT.name
                ) {

                    Toast.makeText(
                        requireContext(),

                        "Введите другое название набора",

                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                val preset =
                    buildPresetFromEditor(
                        name
                    )

                skinStorage.savePreset(
                    preset
                )

                skinStorage.setActivePreset(
                    preset.name
                )

                refreshSavedSkins(
                    selectedName =
                        preset.name
                )

                Toast.makeText(
                    requireContext(),

                    "Набор сохранён и применён",

                    Toast.LENGTH_SHORT
                ).show()
            }

        buttonApplySkin
            .setOnClickListener {

                val preset =
                    getSelectedSavedPreset()
                        ?: return@setOnClickListener

                skinStorage.setActivePreset(
                    preset.name
                )

                loadPresetIntoEditor(
                    preset
                )

                Toast.makeText(
                    requireContext(),

                    "Набор применён",

                    Toast.LENGTH_SHORT
                ).show()
            }

        buttonDeleteSkin
            .setOnClickListener {

                val preset =
                    getSelectedSavedPreset()
                        ?: return@setOnClickListener

                if (
                    !skinStorage.deletePreset(
                        preset.name
                    )
                ) {

                    Toast.makeText(
                        requireContext(),

                        "Стандартный набор удалить нельзя",

                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                refreshSavedSkins()

                loadPresetIntoEditor(
                    skinStorage
                        .getActivePreset()
                )

                Toast.makeText(
                    requireContext(),

                    "Набор удалён",

                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun buildPresetFromEditor(
        name: String
    ): BugSkinPreset {

        return BugSkinPreset(

            name =
                name,

            color =
                Color.rgb(
                    seekSkinRed.progress,
                    seekSkinGreen.progress,


                    seekSkinBlue.progress
                ),

            sizeMultiplier =
                seekSkinSize.progress /
                        100f,

            texture =
                BugTexture.values()[
                    spinnerSkinTexture
                        .selectedItemPosition
                ],

            mood =
                BugMood.values()[
                    spinnerSkinMood
                        .selectedItemPosition
                ]
        )
    }

    private fun loadPresetIntoEditor(
        preset: BugSkinPreset
    ) {

        editSkinName.setText(

            if (
                preset ==
                BugSkinPreset.DEFAULT
            ) {
                ""
            } else {
                preset.name
            }
        )

        seekSkinRed.progress =
            Color.red(
                preset.color
            )

        seekSkinGreen.progress =
            Color.green(
                preset.color
            )

        seekSkinBlue.progress =
            Color.blue(
                preset.color
            )

        seekSkinSize.progress =
            (
                    preset.sizeMultiplier *
                            100f
                    )
                .toInt()
                .coerceIn(
                    50,
                    150
                )

        spinnerSkinTexture
            .setSelection(
                preset.texture.ordinal
            )

        spinnerSkinMood
            .setSelection(
                preset.mood.ordinal
            )

        viewSkinColorPreview
            .setBackgroundColor(
                preset.color
            )
    }

    private fun refreshSavedSkins(
        selectedName: String? = null
    ) {

        val presets =
            skinStorage
                .getPresets()

        val adapter =
            ArrayAdapter(
                requireContext(),

                android.R.layout
                    .simple_spinner_item,

                presets.map {
                    it.name
                }

            ).apply {

                setDropDownViewResource(
                    android.R.layout
                        .simple_spinner_dropdown_item
                )
            }

        spinnerSavedSkins.adapter =
            adapter

        val targetName =
            selectedName
                ?: skinStorage
                    .getActivePreset()
                    .name

        val targetIndex =
            presets.indexOfFirst {

                it.name ==
                        targetName
            }

        if (targetIndex >= 0) {

            spinnerSavedSkins
                .setSelection(
                    targetIndex
                )
        }
    }

    private fun getSelectedSavedPreset():
            BugSkinPreset? {

        val selectedName =
            spinnerSavedSkins
                .selectedItem
                ?.toString()
                ?: return null

        return skinStorage
            .getPresets()
            .firstOrNull {

                it.name ==
                        selectedName
            }
    }

    private fun saveSettings(
        gameSpeed: Int,
        maxBugs: Int,
        bonusInterval: Int,
        roundDuration: Int
    ) {

        storage.save(

            GameSettings(
                gameSpeed =
                    gameSpeed,

                maxBugs =
                    maxBugs,

                bonusInterval =
                    bonusInterval,

                roundDuration =
                    roundDuration
            )
        )
    }

    private fun setupSeekBar(
        seekBar: SeekBar,
        onChange: (Int) -> Unit
    ) {

        onChange(
            seekBar.progress
        )

        seekBar
            .setOnSeekBarChangeListener(

                object :
                    SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {

                        onChange(
                            progress
                        )
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {
                    }

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {
                    }
                }
            )
    }
}