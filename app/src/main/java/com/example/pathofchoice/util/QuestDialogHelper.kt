package com.example.pathofchoice.util

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.pathofchoice.R
import com.example.pathofchoice.data.QuestRegistry
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.example.pathofchoice.models.Quest

object QuestDialogHelper {
    fun showQuestLog(context: Context, saveRepo: SaveRepository, onQuestAccepted: (Quest) -> Unit = {}) {
        val lastCharId = saveRepo.getLastCharacterId() ?: return
        val player = saveRepo.getAllCharacters().find { it.id == lastCharId } ?: return

        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_quest_log, null)
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        val tvMainQuestTitle = dialogView.findViewById<TextView>(R.id.tvMainQuestTitle)
        val tvMainQuestDesc = dialogView.findViewById<TextView>(R.id.tvMainQuestDesc)
        val tvMainQuestObjectiveLabel = dialogView.findViewById<TextView>(R.id.tvMainQuestObjectiveLabel)
        val llMainQuestObjectives = dialogView.findViewById<LinearLayout>(R.id.llMainQuestObjectives)
        val tvMainQuestRewards = dialogView.findViewById<TextView>(R.id.tvMainQuestRewards)
        val btnAcceptMainQuest = dialogView.findViewById<Button>(R.id.btnAcceptMainQuest)

        val activeQuest = player.activeQuestId?.let { QuestRegistry.getQuestById(context, it) }

        if (activeQuest != null) {
            tvMainQuestTitle.text = activeQuest.title
            tvMainQuestDesc.text = activeQuest.description
            tvMainQuestObjectiveLabel.visibility = View.VISIBLE
            llMainQuestObjectives.visibility = View.VISIBLE
            btnAcceptMainQuest.visibility = View.GONE

            llMainQuestObjectives.removeAllViews()
            activeQuest.targetEnemies.forEach { enemyName ->
                val tvObj = TextView(context).apply {
                    val defeated = player.activeQuestProgress.contains(enemyName)
                    text = if (defeated) "✔  $enemyName" else "⚔  $enemyName"
                    setTextColor(
                        if (defeated) context.getColor(R.color.village_green_top)
                        else context.getColor(R.color.crimson_dark)
                    )
                    textSize = 14f
                    typeface = android.graphics.Typeface.SERIF
                    setPadding(0, 4, 0, 4)
                }
                llMainQuestObjectives.addView(tvObj)
            }

            tvMainQuestRewards.text = context.getString(R.string.quest_rewards_summary, activeQuest.rewardGold, activeQuest.rewardXp)
            tvMainQuestRewards.visibility = View.VISIBLE
        } else {

            val nextQuest = QuestRegistry.getQuests(context).find { quest ->
                !player.completedQuests.contains(quest.id) &&
                (quest.prereqQuestId == null || player.completedQuests.contains(quest.prereqQuestId))
            }

            if (nextQuest != null) {
                tvMainQuestTitle.text = nextQuest.title
                tvMainQuestDesc.text = nextQuest.description
                tvMainQuestObjectiveLabel.visibility = View.GONE
                llMainQuestObjectives.visibility = View.GONE
                tvMainQuestRewards.text = context.getString(R.string.quest_rewards_summary, nextQuest.rewardGold, nextQuest.rewardXp)
                tvMainQuestRewards.visibility = View.VISIBLE

                if (player.level >= nextQuest.requiredLevel) {
                    btnAcceptMainQuest.visibility = View.VISIBLE
                    btnAcceptMainQuest.isEnabled = true
                    btnAcceptMainQuest.text = context.getString(R.string.quest_accept_btn)
                    btnAcceptMainQuest.setOnClickListener {
                        val updatedPlayer = player.copy(
                            activeQuestId = nextQuest.id,
                            activeQuestProgress = emptyList()
                        )
                        saveRepo.saveCharacter(updatedPlayer)
                        dialog.dismiss()
                        onQuestAccepted(nextQuest)
                    }
                } else {
                    btnAcceptMainQuest.visibility = View.VISIBLE
                    btnAcceptMainQuest.isEnabled = false
                    btnAcceptMainQuest.text = context.getString(R.string.level_required, nextQuest.requiredLevel)
                }
            } else {
                tvMainQuestTitle.text = context.getString(R.string.quest_congratulations)
                tvMainQuestDesc.text = context.getString(R.string.quest_all_completed)
                tvMainQuestObjectiveLabel.visibility = View.GONE
                llMainQuestObjectives.visibility = View.GONE
                tvMainQuestRewards.visibility = View.GONE
                btnAcceptMainQuest.visibility = View.GONE
            }
        }

        val cvSideQuest = dialogView.findViewById<View>(R.id.cvSideQuest)
        val tvSideQuestTitle = dialogView.findViewById<TextView>(R.id.tvSideQuestTitle)
        val tvSideQuestDesc = dialogView.findViewById<TextView>(R.id.tvSideQuestDesc)
        val tvSideQuestObjective = dialogView.findViewById<TextView>(R.id.tvSideQuestObjective)
        val tvSideQuestRewards = dialogView.findViewById<TextView>(R.id.tvSideQuestRewards)

        val isGearUpCompleted = player.completedQuests.contains("quest_gear_up")
        val isGearUpActive = player.activeSideQuestId == "quest_gear_up"

        if (isGearUpActive && !isGearUpCompleted) {
            cvSideQuest.visibility = View.VISIBLE
            tvSideQuestTitle.text = context.getString(R.string.quest_title_gear_up)
            tvSideQuestDesc.text = context.getString(R.string.quest_desc_gear_up)

            val tier = if (player.level >= 10) 2 else 1
            val ownedCount = countOwnedSetItems(player, tier)
            tvSideQuestObjective.text = context.getString(R.string.quest_obj_gear_up) + " ($ownedCount/5)"
            tvSideQuestRewards.text = context.getString(R.string.quest_rewards_summary, 200, 100)
        } else {
            cvSideQuest.visibility = View.GONE
        }

        val tvCompletedQuestsList = dialogView.findViewById<TextView>(R.id.tvCompletedQuestsList)
        val completedList = player.completedQuests.mapNotNull { id ->
            if (id == "quest_gear_up") context.getString(R.string.quest_title_gear_up)
            else QuestRegistry.getQuestById(context, id)?.title
        }

        tvCompletedQuestsList.text = if (completedList.isEmpty()) context.getString(R.string.quest_none) else completedList.joinToString(", ")

        dialog.show()
    }

    private fun countOwnedSetItems(player: CharacterData, tier: Int): Int {
        val requiredIds = when (player.characterClass) {
            "warrior" -> listOf("war_helmet_$tier", "war_chest_$tier", "war_pants_$tier", "war_boots_$tier", "war_sword_$tier")
            "mage" -> listOf("mag_hat_$tier", "mag_robe_$tier", "mag_pants_$tier", "mag_sandals_$tier", "mag_staff_$tier")
            "rogue" -> listOf("rog_hood_$tier", "rog_tunic_$tier", "rog_leggings_$tier", "rog_boots_$tier", "rog_daggers_$tier")
            else -> emptyList()
        }

        val allPlayerItemIds = player.inventory + player.chestInventory + listOfNotNull(
            player.equippedWeapon, player.equippedHelmet, player.equippedChestplate,
            player.equippedPants, player.equippedBoots
        )

        return requiredIds.count { allPlayerItemIds.contains(it) }
    }

    fun hasFullTier1Set(player: CharacterData): Boolean {
        return countOwnedSetItems(player, 1) == 5
    }

    fun hasFullTier2Set(player: CharacterData): Boolean {
        return countOwnedSetItems(player, 2) == 5
    }

    fun checkAndTriggerGearUpQuest(player: CharacterData, saveRepo: SaveRepository, context: Context): CharacterData {
        val alreadyInteracted = player.activeSideQuestId == "quest_gear_up" || player.completedQuests.contains("quest_gear_up")
        if (!alreadyInteracted) {
            if (player.gold >= 680 || player.level >= 5) {
                val updated = player.copy(activeSideQuestId = "quest_gear_up")
                saveRepo.saveCharacter(updated)
                android.widget.Toast.makeText(
                    context,
                    context.getString(R.string.quest_unlocked_toast, context.getString(R.string.quest_title_gear_up)),
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return updated
            }
        }
        return player
    }

    fun checkAndCompleteGearUpQuest(player: CharacterData, saveRepo: SaveRepository, context: Context): CharacterData {
        if (player.activeSideQuestId == "quest_gear_up" && !player.completedQuests.contains("quest_gear_up")) {
            if (hasFullTier1Set(player) || hasFullTier2Set(player)) {
                val newCompleted = player.completedQuests.toMutableList().apply { add("quest_gear_up") }
                val updated = player.copy(
                    activeSideQuestId = null,
                    completedQuests = newCompleted,
                    gold = player.gold + 200,
                    xp = player.xp + 100
                )
                val finalPlayer = checkLevelUp(updated, context)
                saveRepo.saveCharacter(finalPlayer)

                android.app.AlertDialog.Builder(context)
                    .setTitle(R.string.quest_completed_title)
                    .setMessage(context.getString(R.string.quest_gear_up_completed_msg, 200, 100))
                    .setPositiveButton(R.string.quest_awesome_btn, null)
                    .show()

                return finalPlayer
            }
        }
        return player
    }

    fun checkLevelUp(player: CharacterData, context: Context): CharacterData {
        var newLevel = player.level
        var newXp = player.xp
        var newStatPoints = player.statPoints
        var bonusStr = 0
        var bonusMag = 0
        var bonusVit = 0
        var bonusAgi = 0

        while (newXp >= newLevel * 100 && newLevel < 100) {
            newXp -= newLevel * 100
            newLevel++
            newStatPoints += 5

            if (newLevel % 10 == 0) {
                bonusStr += 2
                bonusMag += 2
                bonusVit += 2
                bonusAgi += 2
            }
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.level_up_message, newLevel),
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        return player.copy(
            level = newLevel,
            xp = newXp,
            statPoints = newStatPoints,
            strength = player.strength + bonusStr,
            magic = player.magic + bonusMag,
            vitality = player.vitality + bonusVit,
            agility = player.agility + bonusAgi
        )
    }
}
