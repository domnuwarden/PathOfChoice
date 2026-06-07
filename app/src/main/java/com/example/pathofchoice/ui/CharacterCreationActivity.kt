package com.example.pathofchoice.ui

import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pathofchoice.R
import com.example.pathofchoice.data.ClassRegistry
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.google.android.material.textfield.TextInputEditText
import android.widget.ImageView
import com.example.pathofchoice.util.MusicManager

class CharacterCreationActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_main_menu", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }
    private lateinit var etName: TextInputEditText
    private lateinit var rgGender: RadioGroup
    private lateinit var rgClass: RadioGroup
    private lateinit var btnCreate: Button
    private lateinit var ivCharacterSprite: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_character_creation)

        saveRepository = SaveRepository(this)
        etName = findViewById(R.id.etName)
        rgGender = findViewById(R.id.rgGender)
        rgClass = findViewById(R.id.rgClass)
        btnCreate = findViewById(R.id.btnCreate)
        ivCharacterSprite = findViewById(R.id.ivCharacterSprite)

        rgGender.setOnCheckedChangeListener { _, _ -> updateSprite() }
        rgClass.setOnCheckedChangeListener { _, _ -> updateSprite() }

        updateSprite()

        btnCreate.setOnClickListener {
            handleCreation()
        }
    }

    private fun updateSprite() {
        val isFemale = rgGender.checkedRadioButtonId == R.id.rbFemale
        val suffix = if (isFemale) "_f" else "_m"

        val classPrefix = when (rgClass.checkedRadioButtonId) {
            R.id.rbMage -> "char_mage"
            R.id.rbRogue -> "char_rogue"
            else -> "char_knight"
        }

        val resourceName = classPrefix + suffix
        val resId = resources.getIdentifier(resourceName, "drawable", packageName)
        if (resId != 0) {
            ivCharacterSprite.setImageResource(resId)
        }
    }

    private fun handleCreation() {
        val name = etName.text.toString().trim()
        val selectedGenderId = rgGender.checkedRadioButtonId
        val selectedClassId = rgClass.checkedRadioButtonId

        if (name.isEmpty()) {
            etName.error = getString(R.string.error_empty_name)
            return
        }

        val gender = when (selectedGenderId) {
            R.id.rbMale -> getString(R.string.male)
            R.id.rbFemale -> getString(R.string.female)
            else -> {
                Toast.makeText(this, getString(R.string.cc_error_select_gender), Toast.LENGTH_SHORT).show()
                return
            }
        }

        val classId = when (selectedClassId) {
            R.id.rbWarrior -> "warrior"
            R.id.rbMage -> "mage"
            R.id.rbRogue -> "rogue"
            else -> "warrior"
        }

        val selectedClass = ClassRegistry.getClassById(this, classId) ?: ClassRegistry.getClasses(this)[0]

        val characterId = "char_${System.currentTimeMillis()}"
        val character = CharacterData(
            id = characterId,
            name = name,
            gender = gender,
            characterClass = classId,
            strength = selectedClass.startStrength,
            magic = selectedClass.startMagic,
            vitality = selectedClass.startVitality,
            agility = selectedClass.startAgility
        )

        saveRepository.saveCharacter(character)

        Toast.makeText(this, getString(R.string.cc_msg_created, name, selectedClass.name), Toast.LENGTH_SHORT).show()

        finish()
    }
}
