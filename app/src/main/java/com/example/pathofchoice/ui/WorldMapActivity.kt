package com.example.pathofchoice.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pathofchoice.R
import com.example.pathofchoice.data.RegionRegistry
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.example.pathofchoice.models.Region
import com.example.pathofchoice.util.MusicManager
import com.example.pathofchoice.util.QuestDialogHelper
import com.example.pathofchoice.models.DialogueLine
import com.example.pathofchoice.util.DialogueManager

class WorldMapActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_world_map", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
        loadPlayerData()
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }
    private var currentPlayer: CharacterData? = null

    private lateinit var overlayDialog: View
    private lateinit var tvDialogRegionLvl: TextView
    private lateinit var tvDialogRegionDesc: TextView
    private lateinit var tvDialogEnemiesList: TextView
    private lateinit var btnDialogEnter: Button
    private lateinit var btnDialogBoss: Button
    private lateinit var btnDialogClose: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_world_map)

        saveRepository = SaveRepository(this)

        overlayDialog = findViewById(R.id.overlayRegionDialog)
        tvDialogRegionLvl = findViewById(R.id.tvDialogRegionLvl)
        tvDialogRegionDesc = findViewById(R.id.tvDialogRegionDesc)
        tvDialogEnemiesList = findViewById(R.id.tvDialogEnemiesList)
        btnDialogEnter = findViewById(R.id.btnDialogEnter)
        btnDialogBoss = findViewById(R.id.btnDialogBoss)
        btnDialogClose = findViewById(R.id.btnDialogClose)

        val btnQuestLog = findViewById<Button>(R.id.btnQuestLog)
        btnQuestLog.setOnClickListener {
            QuestDialogHelper.showQuestLog(this, saveRepository) { acceptedQuest ->
                triggerQuestAcceptedDialogue(acceptedQuest)
            }
        }

        btnDialogClose.setOnClickListener {
            overlayDialog.visibility = View.GONE
        }
        overlayDialog.setOnClickListener {
            overlayDialog.visibility = View.GONE
        }

        val dialogInnerCard = findViewById<View>(R.id.tvDialogRegionLvl).parent as View
        dialogInnerCard.setOnClickListener {

        }

        loadPlayerData()
        setupMapRegions()
    }

    private fun loadPlayerData() {
        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        currentPlayer = allChars.find { it.id == lastCharId }
    }

    private fun setupMapRegions() {
        val regions = RegionRegistry.getRegions(this)

        val woodsRegion = regions.find { it.id == "woods" }
        val cavesRegion = regions.find { it.id == "caves" }
        val desertRegion = regions.find { it.id == "desert" }
        val citadelRegion = regions.find { it.id == "citadel" }

        woodsRegion?.let { bindRegionHitbox(findViewById(R.id.viewWoodsHitbox), it) }
        cavesRegion?.let { bindRegionHitbox(findViewById(R.id.viewCavesHitbox), it) }
        desertRegion?.let { bindRegionPin(findViewById(R.id.viewDesertHitbox), it) }
        citadelRegion?.let { bindRegionPin(findViewById(R.id.viewCitadelHitbox), it) }
    }

    private fun bindRegionHitbox(hitboxView: View, region: Region) {
        hitboxView.setOnClickListener {
            showRegionDialog(region)
        }
    }

    private fun bindRegionPin(hitboxView: View, region: Region) {
        hitboxView.setOnClickListener {
            showRegionDialog(region)
        }
    }

    private fun showRegionDialog(region: Region) {
        val player = currentPlayer
        var isLocked = player != null && player.level < region.minLevel
        var lockReason = ""

        if (player != null) {
            val completed = player.completedQuests
            when (region.id) {
                "woods" -> {
                    if (!completed.contains("quest_tutorial")) {
                        isLocked = true
                        lockReason = "Requires 'First Steps' Completed"
                    }
                }
                "desert" -> {
                    if (!completed.contains("quest_woods_slay_all")) {
                        isLocked = true
                        lockReason = "Requires 'Woods Cleansing' Completed"
                    }
                }
                "caves" -> {
                    if (!completed.contains("quest_desert_slay_all")) {
                        isLocked = true
                        lockReason = "Requires 'Sands Patrol' Completed"
                    }
                }
                "citadel" -> {
                    if (!completed.contains("quest_cave_slay_all")) {
                        isLocked = true
                        lockReason = "Requires 'Glittering Abyss' Completed"
                    }
                }
            }
        }

        tvDialogRegionLvl.text = getString(R.string.level_required, region.minLevel)
        tvDialogRegionDesc.text = region.description

        val enemyNames = region.possibleEnemies.joinToString(", ") { it.name }
        tvDialogEnemiesList.text = enemyNames

        if (isLocked) {
            btnDialogEnter.text = if (lockReason.isNotEmpty()) lockReason else getString(R.string.world_map_locked_text, region.minLevel)
            btnDialogEnter.isEnabled = false
            btnDialogEnter.alpha = 0.5f
        } else {
            btnDialogEnter.text = getString(R.string.world_map_enter)
            btnDialogEnter.isEnabled = true
            btnDialogEnter.alpha = 1.0f
            btnDialogEnter.setOnClickListener {
                val intent = Intent(this, CombatActivity::class.java)
                intent.putExtra("REGION_ID", region.id)
                startActivity(intent)
            }
        }

        if (region.id == "citadel" && player != null) {
            btnDialogBoss.visibility = View.VISIBLE
            val isBossBeaten = player.completedQuests.contains("quest_citadel_boss")
            val isBossLocked = player.level < 30 ||
                    !player.completedQuests.contains("quest_citadel_slay_all") ||
                    !QuestDialogHelper.hasFullTier2Set(player)

            if (isBossBeaten) {
                btnDialogBoss.isEnabled = false
                btnDialogBoss.alpha = 0.5f
                btnDialogBoss.text = getString(R.string.world_map_boss_defeated)
            } else if (isBossLocked) {
                btnDialogBoss.isEnabled = false
                btnDialogBoss.alpha = 0.5f
                val reason = when {
                    player.level < 30 -> getString(R.string.world_map_boss_req_lvl, 30)
                    !player.completedQuests.contains("quest_citadel_slay_all") -> getString(R.string.world_map_boss_req_quest)
                    !QuestDialogHelper.hasFullTier2Set(player) -> getString(R.string.world_map_boss_req_gear)
                    else -> getString(R.string.world_map_boss_locked)
                }
                btnDialogBoss.text = reason
            } else {
                btnDialogBoss.isEnabled = true
                btnDialogBoss.alpha = 1.0f
                btnDialogBoss.text = getString(R.string.world_map_confront_boss)
                btnDialogBoss.setOnClickListener {
                    val intent = Intent(this, CombatActivity::class.java)
                    intent.putExtra("REGION_ID", "citadel")
                    intent.putExtra("IS_BOSS_FIGHT", true)
                    startActivity(intent)
                }
            }
        } else {
            btnDialogBoss.visibility = View.GONE
        }

        overlayDialog.visibility = View.VISIBLE
    }

    private fun setMapButtonsEnabled(enabled: Boolean) {
        findViewById<View>(R.id.viewWoodsHitbox).isEnabled = enabled
        findViewById<View>(R.id.viewCavesHitbox).isEnabled = enabled
        findViewById<View>(R.id.viewDesertHitbox).isEnabled = enabled
        findViewById<View>(R.id.viewCitadelHitbox).isEnabled = enabled
        findViewById<View>(R.id.btnQuestLog).isEnabled = enabled
    }

    private fun triggerQuestAcceptedDialogue(quest: com.example.pathofchoice.models.Quest) {
        setMapButtonsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)

        val lines = listOf(
            DialogueLine("System", "New quest tracked: '${quest.title}'.", R.drawable.ic_xp_star),
            DialogueLine("System", "Objective: ${quest.targetObjective}.", R.drawable.ic_xp_star)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            setMapButtonsEnabled(true)
        }
        dialogueManager.startDialogue(lines)
    }
}
