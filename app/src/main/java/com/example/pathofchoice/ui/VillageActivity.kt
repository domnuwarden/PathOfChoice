package com.example.pathofchoice.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.pathofchoice.R
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.util.MusicManager
import com.example.pathofchoice.util.QuestDialogHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.pathofchoice.models.DialogueLine
import com.example.pathofchoice.util.DialogueManager

class VillageActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository
    private lateinit var tvVillageTitle: TextView
    private lateinit var tvWelcomeMessage: TextView
    private lateinit var btnExplore: View
    private lateinit var btnShop: View
    private lateinit var btnHome: View

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_village", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }

        val lastCharId = saveRepository.getLastCharacterId()
        if (lastCharId != null) {
            var player = saveRepository.getAllCharacters().find { it.id == lastCharId }
            if (player != null) {
                player = QuestDialogHelper.checkAndTriggerGearUpQuest(player, saveRepository, this)
                QuestDialogHelper.checkAndCompleteGearUpQuest(player, saveRepository, this)

                val prefs = getSharedPreferences("PathOfChoicePrefs", MODE_PRIVATE)
                val concludeKey = "final_conclude_shown_${player.id}"
                val hasShownConclude = prefs.getBoolean(concludeKey, false)
                if (player.completedQuests.contains("quest_citadel_boss") && !hasShownConclude) {
                    prefs.edit().putBoolean(concludeKey, true).apply()
                    triggerFinalConcludeDialogue(player)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_village)

        saveRepository = SaveRepository(this)
        tvVillageTitle = findViewById(R.id.tvVillageTitle)
        tvWelcomeMessage = findViewById(R.id.tvWelcomeMessage)
        btnExplore = findViewById(R.id.btnExplore)
        btnShop = findViewById(R.id.btnShop)
        btnHome = findViewById(R.id.btnHome)

        val btnQuestLog = findViewById<View>(R.id.btnQuestLog)
        btnQuestLog.setOnClickListener {
            QuestDialogHelper.showQuestLog(this, saveRepository) { acceptedQuest ->
                val lastId = saveRepository.getLastCharacterId()
                if (lastId != null) {
                    var player = saveRepository.getAllCharacters().find { it.id == lastId }
                    if (player != null) {
                        player = QuestDialogHelper.checkAndTriggerGearUpQuest(player, saveRepository, this)
                        QuestDialogHelper.checkAndCompleteGearUpQuest(player, saveRepository, this)
                    }
                }
                triggerQuestAcceptedDialogue(acceptedQuest)
            }
        }

        displayWelcomeMessage()

        btnExplore.setOnClickListener {
            val intent = Intent(this, WorldMapActivity::class.java)
            startActivity(intent)
        }

        btnShop.setOnClickListener {
            val intent = Intent(this, ShopActivity::class.java)
            startActivity(intent)
        }

        btnHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }

        if (!hasShownGreeting) {
            hasShownGreeting = true
            triggerVillageDialogue()
        }
    }

    companion object {
        private var hasShownGreeting = false
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        btnExplore.isEnabled = enabled
        btnShop.isEnabled = enabled
        btnHome.isEnabled = enabled
        findViewById<View>(R.id.btnQuestLog).isEnabled = enabled
    }

    private fun triggerVillageDialogue() {
        setButtonsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)

        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        val player = allChars.find { it.id == lastCharId }
        val playerName = player?.name ?: "Hero"

        val lines = listOf(
            DialogueLine("Village Elder", "Greetings, $playerName. Welcome back to our quiet village square.", R.drawable.ic_xp_star),
            DialogueLine("Village Elder", "Darkness gathers at the Citadel. Make sure you gear up at the shop and prepare yourself well.", R.drawable.ic_xp_star)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            setButtonsEnabled(true)
        }
        dialogueManager.startDialogue(lines)
    }

    private fun displayWelcomeMessage() {
        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        val currentChar = allChars.find { it.id == lastCharId }

        currentChar?.let {
            tvWelcomeMessage.text = getString(R.string.welcome_back, it.name)
        }
    }

    private fun triggerQuestAcceptedDialogue(quest: com.example.pathofchoice.models.Quest) {
        setButtonsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)

        val lines = listOf(
            DialogueLine("Elder", "You have accepted the quest: '${quest.title}'.", R.drawable.ic_xp_star),
            DialogueLine("Elder", "Objective: ${quest.targetObjective}. Be careful out there, Hero!", R.drawable.ic_xp_star)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            setButtonsEnabled(true)
        }
        dialogueManager.startDialogue(lines)
    }

    private fun triggerFinalConcludeDialogue(player: com.example.pathofchoice.models.CharacterData) {
        setButtonsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)

        val karmaLabel = when {
            player.karma >= 40 -> "paragon"
            player.karma <= -40 -> "renegade"
            else -> "neutral"
        }

        val lines = when (karmaLabel) {
            "paragon" -> listOf(
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_paragon_1), R.drawable.ic_xp_star),
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_paragon_2), R.drawable.ic_xp_star),
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_generic_last), R.drawable.ic_xp_star)
            )
            "renegade" -> listOf(
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_renegade_1), R.drawable.ic_xp_star),
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_renegade_2), R.drawable.ic_xp_star),
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_generic_last), R.drawable.ic_xp_star)
            )
            else -> listOf(
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_wanderer_1), R.drawable.ic_xp_star),
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_wanderer_2), R.drawable.ic_xp_star),
                DialogueLine(getString(R.string.dialogue_elder), getString(R.string.village_end_generic_last), R.drawable.ic_xp_star)
            )
        }

        val dialogueManager = DialogueManager(dialogueView) {
            setButtonsEnabled(true)
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.quest_congratulations)
                .setMessage(R.string.village_congrats_message)
                .setPositiveButton(R.string.quest_awesome_btn, null)
                .show()
        }
        dialogueManager.startDialogue(lines)
    }
}
