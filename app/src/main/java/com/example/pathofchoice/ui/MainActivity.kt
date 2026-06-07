package com.example.pathofchoice.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pathofchoice.R
import com.example.pathofchoice.data.SaveRepository
import com.google.firebase.auth.FirebaseAuth
import com.example.pathofchoice.util.MusicManager

class MainActivity : AppCompatActivity() {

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (FirebaseAuth.getInstance().currentUser == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        saveRepository = SaveRepository(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val titleGroup = findViewById<android.view.View>(R.id.etTitleGroup)
        val pulseAnimation = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.pulse)
        titleGroup.startAnimation(pulseAnimation)

        val btStart = findViewById<Button>(R.id.btStart)
        btStart.setOnClickListener {
            handleStartGame()
        }

        saveRepository.fetchCharactersFromCloud { }

        val btNewGame = findViewById<Button>(R.id.btNewGame)
        btNewGame.setOnClickListener {
            handleNewGame()
        }

        val btLoadFile = findViewById<Button>(R.id.btLoadFile)
        btLoadFile.setOnClickListener {
            val intent = Intent(this, LoadFileActivity::class.java)
            startActivity(intent)
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(enabled = true) {
                override fun handleOnBackPressed() {
                    showExitDialog()
                }
            }
        )
    }

    private fun handleStartGame() {
        val lastCharacter = saveRepository.getLastCharacterId()

        if (lastCharacter == null) {
            showNoCharacterDialog()
        } else {
            if (!saveRepository.isTutorialCompleted(lastCharacter)) {
                val intent = Intent(this, CombatActivity::class.java)
                intent.putExtra("IS_TUTORIAL", true)
                startActivity(intent)
            } else {
                val intent = Intent(this, VillageActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun handleNewGame() {
        val intent = Intent(this, CharacterCreationActivity::class.java)
        startActivity(intent)
    }

    private fun showNoCharacterDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.no_character_title)
            .setMessage(R.string.no_character_message)
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    private fun showExitDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.exit_dialog_title)
            .setMessage(R.string.exit_dialog_message)
            .setPositiveButton(R.string.yes) { _, _ ->
                finish()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
}
