package com.example.pathofchoice.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.pathofchoice.R
import com.example.pathofchoice.util.MusicManager
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.DialogueLine
import com.example.pathofchoice.util.DialogueManager

class HomeActivity : AppCompatActivity() {

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_dorm", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }

    private lateinit var saveRepository: SaveRepository
    private lateinit var btnWardrobe: View
    private lateinit var btnChest: View
    private lateinit var btnStats: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        saveRepository = SaveRepository(this)
        btnWardrobe = findViewById(R.id.btnWardrobe)
        btnChest = findViewById(R.id.btnChest)
        btnStats = findViewById(R.id.btnStats)

        btnWardrobe.setOnClickListener {
            val intent = Intent(this, WardrobeActivity::class.java)
            startActivity(intent)
        }

        btnChest.setOnClickListener {
            val intent = Intent(this, ChestActivity::class.java)
            startActivity(intent)
        }

        btnStats.setOnClickListener {
            val intent = Intent(this, StatsActivity::class.java)
            startActivity(intent)
        }

        if (!hasShownDormGreeting) {
            hasShownDormGreeting = true
            triggerDormDialogue()
        }
    }

    companion object {
        private var hasShownDormGreeting = false
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        btnWardrobe.isEnabled = enabled
        btnChest.isEnabled = enabled
        btnStats.isEnabled = enabled
    }

    private fun triggerDormDialogue() {
        setButtonsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)

        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        val player = allChars.find { it.id == lastCharId }
        val classType = player?.characterClass?.lowercase() ?: "hero"

        val lines = listOf(
            DialogueLine("Thoughts", "It is quiet in the dorm room. A perfect place to prepare before a long journey.", null),
            DialogueLine("Thoughts", "I can use the Wardrobe to equip my gear, or inspect the Chest to view stored items.", null)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            setButtonsEnabled(true)
        }
        dialogueManager.startDialogue(lines)
    }
}
