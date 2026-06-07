package com.example.pathofchoice.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.pathofchoice.R
import com.example.pathofchoice.data.ClassRegistry
import com.example.pathofchoice.data.ItemRegistry
import com.example.pathofchoice.data.RegionRegistry
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.Enemy
import com.example.pathofchoice.models.Item
import com.example.pathofchoice.models.ItemType
import com.example.pathofchoice.models.Skill
import com.example.pathofchoice.models.StatType
import com.example.pathofchoice.models.EffectType
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.pathofchoice.data.QuestRegistry
import com.example.pathofchoice.util.QuestDialogHelper
import com.example.pathofchoice.util.MusicManager
import com.example.pathofchoice.models.DialogueLine
import com.example.pathofchoice.util.DialogueManager
import android.view.View

class CombatActivity : AppCompatActivity() {

    private var isFemale: Boolean = false
    private var isBossFight: Boolean = false
    private var isBossBeaten: Boolean = false
    private var isTutorialCompleted: Boolean = false

    private val mapPositions by lazy {
        mapOf(
            R.drawable.bg_training_hall to BattlerPositions(0.20f, 0.65f, 0.80f, 0.65f),
            R.drawable.bg_whispering_woods to BattlerPositions(0.20f, 0.70f, 0.80f, 0.70f),
            R.drawable.bg_crystal_caves to BattlerPositions(0.22f, 0.60f, 0.78f, 0.60f),
            R.drawable.bg_scorched_sands to BattlerPositions(0.20f, 0.65f, 0.80f, 0.65f),
            R.drawable.bg_dark_citadel to BattlerPositions(0.18f, 0.70f, 0.82f, 0.70f)
        )
    }
    private val defaultPositions = BattlerPositions(0.20f, 0.65f, 0.80f, 0.65f)

    private lateinit var ivCombatBackground: ImageView
    private lateinit var ivEnemySprite: ImageView
    private lateinit var ivPlayerSprite: ImageView
    private lateinit var tvEnemyName: TextView
    private lateinit var pbEnemyHealth: ProgressBar
    private lateinit var tvEnemyHealthText: TextView
    private lateinit var btnAttack: Button
    private lateinit var btnSkills: Button
    private lateinit var btnDefend: Button
    private lateinit var btnItem: Button
    private lateinit var btnEscape: Button

    private lateinit var overlayKarmaChoice: View
    private lateinit var tvKarmaChoiceTitle: TextView
    private lateinit var tvKarmaChoiceDesc: TextView
    private lateinit var btnKarmaParagon: Button
    private lateinit var btnKarmaNeutral: Button
    private lateinit var btnKarmaRenegade: Button

    private lateinit var pbPlayerHealth: ProgressBar
    private lateinit var tvPlayerHealthText: TextView
    private lateinit var pbPlayerMana: ProgressBar
    private lateinit var tvPlayerManaText: TextView
    private lateinit var tvPlayerName: TextView
    private lateinit var tvPlayerLevel: TextView
    private lateinit var llPlayerBuffs: LinearLayout

    private var currentEnemyHp: Int = 0
    private var maxEnemyHp: Int = 0
    private var enemyAttack: Int = 0

    private var currentPlayerHp: Int = 100
    private var maxPlayerHp: Int = 100
    private var currentPlayerMana: Int = 50
    private var maxPlayerMana: Int = 50

    private var isPlayerTurn: Boolean = true
    private var isPlayerDefending: Boolean = false
    private var isEnemyDefending: Boolean = false
    private var isTutorialMode: Boolean = false
    private var playerKarma: Int = 0
    private var playerCharacterId: String? = null
    private var isStartingChoiceMade: Boolean = true

    private var playerLevel: Int = 1
    private var playerXp: Int = 0
    private var statStrength: Int = 10
    private var statMagic: Int = 10
    private var statVitality: Int = 10
    private var statAgility: Int = 10

    private var setBonusStr: Int = 0
    private var setBonusMag: Int = 0
    private var setBonusAgi: Int = 0
    private var setBonusDefMultiplier: Double = 0.5
    private var setBonusFreeManaChance: Double = 0.0
    private var setBonusEscapeChance: Double = 0.5
    private var setBonusEvasionChance: Double = 0.0

    private var buffStrength: Int = 0
    private var buffMagic: Int = 0

    private var currentEnemy: Enemy? = null
    private var playerClass: String = "warrior"
    private val skillCooldowns = mutableMapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combat)

        isTutorialMode = intent.getBooleanExtra("IS_TUTORIAL", false)

        ivCombatBackground = findViewById(R.id.ivCombatBackground)
        ivEnemySprite = findViewById(R.id.ivEnemySprite)
        ivPlayerSprite = findViewById(R.id.ivPlayerSprite)
        tvEnemyName = findViewById(R.id.tvEnemyName)
        pbEnemyHealth = findViewById(R.id.pbEnemyHealth)
        tvEnemyHealthText = findViewById(R.id.tvEnemyHealthText)
        btnAttack = findViewById(R.id.btnAttack)
        btnSkills = findViewById(R.id.btnSkills)
        btnDefend = findViewById(R.id.btnDefend)
        btnItem = findViewById(R.id.btnItem)
        btnEscape = findViewById(R.id.btnEscape)
        pbPlayerHealth = findViewById(R.id.pbPlayerHealth)
        tvPlayerHealthText = findViewById(R.id.tvPlayerHealthText)
        pbPlayerMana = findViewById(R.id.pbPlayerMana)
        tvPlayerManaText = findViewById(R.id.tvPlayerManaText)
        tvPlayerName = findViewById(R.id.tvPlayerName)
        tvPlayerLevel = findViewById(R.id.tvPlayerLevel)
        llPlayerBuffs = findViewById(R.id.llPlayerBuffs)
        isBossFight = intent.getBooleanExtra("IS_BOSS_FIGHT", false)

        overlayKarmaChoice = findViewById(R.id.overlayKarmaChoice)
        tvKarmaChoiceTitle = findViewById(R.id.tvKarmaChoiceTitle)
        tvKarmaChoiceDesc = findViewById(R.id.tvKarmaChoiceDesc)
        btnKarmaParagon = findViewById(R.id.btnKarmaParagon)
        btnKarmaNeutral = findViewById(R.id.btnKarmaNeutral)
        btnKarmaRenegade = findViewById(R.id.btnKarmaRenegade)

        if (isBossFight) {
            btnEscape.isEnabled = false
        }

        val regionId = intent.getStringExtra("REGION_ID")
        setupCombat(regionId)

        ivCombatBackground.post {
            if (isTutorialMode) {
                startTutorial()
            } else if (!isStartingChoiceMade) {
                showLegacyPathChoice()
            }
        }

        btnAttack.setOnClickListener {
            if (isPlayerTurn) handlePlayerAttack()
        }

        btnSkills.setOnClickListener {
            if (isPlayerTurn) showSkillsMenu()
        }

        btnDefend.setOnClickListener {
            if (isPlayerTurn) handlePlayerDefend()
        }

        btnItem.setOnClickListener {
            if (isPlayerTurn) showItemMenu()
        }

        btnEscape.setOnClickListener {
            if (isPlayerTurn) handleEscapeAttempt()
        }
    }

    override fun onResume() {
        super.onResume()
        val bgResId = currentEnemy?.backgroundResId ?: 0
        if (bgResId != 0) {
            val bgmId = getCombatBgmResId(bgResId)
            if (bgmId != 0) {
                MusicManager.play(this, bgmId)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }

    private fun getCombatBgmResId(backgroundResId: Int): Int {
        if (isBossFight) {
            return resources.getIdentifier("bgm_final_boss", "raw", packageName)
        }
        val resourceName = when (backgroundResId) {
            R.drawable.bg_training_hall -> "bgm_combat_dummy"
            R.drawable.bg_whispering_woods -> "bgm_combat_forest"
            R.drawable.bg_crystal_caves -> "bgm_combat_cave"
            R.drawable.bg_scorched_sands -> "bgm_combat_desert"
            R.drawable.bg_dark_citadel -> "bgm_combat_citadel"
            else -> "bgm_combat_forest"
        }
        return resources.getIdentifier(resourceName, "raw", packageName)
    }

    private fun refreshBars() {
        pbEnemyHealth.max = maxEnemyHp
        pbEnemyHealth.progress = currentEnemyHp
        tvEnemyHealthText.text = getString(R.string.bar_format, currentEnemyHp, maxEnemyHp)

        pbPlayerHealth.max = maxPlayerHp
        pbPlayerHealth.progress = currentPlayerHp
        tvPlayerHealthText.text = getString(R.string.bar_format, currentPlayerHp, maxPlayerHp)

        pbPlayerMana.max = maxPlayerMana
        pbPlayerMana.progress = currentPlayerMana
        tvPlayerManaText.text = getString(R.string.bar_format, currentPlayerMana, maxPlayerMana)
    }

    private fun handleEscapeAttempt() {
        isPlayerTurn = false
        val success = Math.random() < setBonusEscapeChance

        if (success) {
            Toast.makeText(this, R.string.escape_success, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, R.string.escape_failed, Toast.LENGTH_SHORT).show()

            ivEnemySprite.postDelayed(
                {
                    handleEnemyTurn()
                },
                1000
            )
        }
    }

    private fun showItemMenu() {
        val saveRepo = SaveRepository(this)
        val lastCharId = saveRepo.getLastCharacterId()
        val player = saveRepo.getAllCharacters().find { it.id == lastCharId }

        val inventoryIds = player?.inventory ?: emptyList()
        val inventoryItems = inventoryIds.mapNotNull { id ->
            ItemRegistry.getItemById(this, id)
        }

        if (inventoryItems.isEmpty()) {
            Toast.makeText(this, R.string.combat_inventory_empty, Toast.LENGTH_SHORT).show()
            return
        }

        val itemNames = inventoryItems.map { it.name }.toTypedArray()

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.combat_inventory_title)
            .setItems(itemNames) { _, which ->
                val selectedItem = inventoryItems[which]
                handleUseItem(selectedItem)
            }
            .setNegativeButton(R.string.combat_close, null)
            .show()
    }

    private fun handleUseItem(item: Item) {
        isPlayerTurn = false

        when (item.type) {
            ItemType.HEALING -> {
                currentPlayerHp += item.effectValue
                if (currentPlayerHp > maxPlayerHp) currentPlayerHp = maxPlayerHp
                refreshBars()
                Toast.makeText(this, getString(R.string.combat_used_hp_potion, item.name, item.effectValue), Toast.LENGTH_SHORT).show()
            }
            ItemType.MANA -> {
                currentPlayerMana += item.effectValue
                if (currentPlayerMana > maxPlayerMana) currentPlayerMana = maxPlayerMana
                refreshBars()
                Toast.makeText(this, getString(R.string.combat_used_mana_potion, item.name, item.effectValue), Toast.LENGTH_SHORT).show()
            }
            ItemType.POWER_UP -> {
                if (item.id.startsWith("strength")) {
                    buffStrength += item.effectValue
                    Toast.makeText(this, getString(R.string.combat_used_strength_potion, item.name, item.effectValue), Toast.LENGTH_SHORT).show()
                } else if (item.id.startsWith("magic")) {
                    buffMagic += item.effectValue
                    Toast.makeText(this, getString(R.string.combat_used_magic_potion, item.name, item.effectValue), Toast.LENGTH_SHORT).show()
                }
            }
            ItemType.OTHER -> {

                Toast.makeText(this, getString(R.string.combat_used_escape_potion, item.name), Toast.LENGTH_SHORT).show()
                consumeAndEndTurn(item.id, escaped = true)
                return
            }
            else -> {
                Toast.makeText(this, R.string.combat_item_cannot_use, Toast.LENGTH_SHORT).show()
                isPlayerTurn = true
                return
            }
        }

        consumeAndEndTurn(item.id)
    }

    private fun consumeAndEndTurn(itemId: String, escaped: Boolean = false) {
        val saveRepo = SaveRepository(this)
        playerCharacterId?.let { id ->
            saveRepo.consumeItem(id, itemId)
        }

        if (escaped) {
            finish()
        } else {
            ivEnemySprite.postDelayed(
                {
                    handleEnemyTurn()
                },
                1000
            )
        }
    }

    private fun showSkillsMenu() {
        val selectedClass = ClassRegistry.getClassById(this, playerClass) ?: return
        val skills = selectedClass.skillIds.mapNotNull { id -> ClassRegistry.getSkillById(this, id) }

        val skillNames = skills.map { skill ->
            val cooldown = skillCooldowns[skill.id] ?: 0
            if (cooldown > 0) {
                getString(R.string.combat_skill_cooldown, skill.name, cooldown)
            } else {
                getString(R.string.combat_skill_mana_cost, skill.name, skill.manaCost)
            }
        }.toTypedArray()

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.skills)
            .setItems(skillNames) { _, which ->
                val selectedSkill = skills[which]
                val currentCD = skillCooldowns[selectedSkill.id] ?: 0

                if (currentCD > 0) {
                    Toast.makeText(this, getString(R.string.combat_skill_cooldown_error, currentCD), Toast.LENGTH_SHORT).show()
                } else if (currentPlayerMana >= selectedSkill.manaCost) {
                    handlePlayerSkill(selectedSkill)
                } else {
                    Toast.makeText(this, R.string.combat_no_mana, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.combat_close, null)
            .show()
    }

    private fun handlePlayerSkill(skill: Skill) {
        isPlayerTurn = false
        isPlayerDefending = false

        performSkillCastEffect(skill.id)

        val isFreeCast = if (skill.statType == StatType.MAGIC) {
            (Math.random() < setBonusFreeManaChance)
        } else false

        if (isFreeCast) {
            Toast.makeText(this, R.string.combat_mana_echo, Toast.LENGTH_SHORT).show()
        } else {
            currentPlayerMana -= skill.manaCost
        }

        refreshBars()

        if (skill.cooldown > 0) {
            skillCooldowns[skill.id] = skill.cooldown
        }

        val basePower = if (skill.statType == StatType.STRENGTH) (statStrength + buffStrength + setBonusStr) else (statMagic + buffMagic + setBonusMag)
        var damage = (basePower * skill.damageMultiplier).toInt()

        if (isEnemyDefending) {
            damage = (damage * 0.5).toInt()
            isEnemyDefending = false
            Toast.makeText(this, getString(R.string.combat_enemy_reduced_damage, currentEnemy?.name), Toast.LENGTH_SHORT).show()
        }

        when (skill.effectType) {
            EffectType.DAMAGE -> {
                if (isTutorialCompleted) {
                    if (playerKarma >= 40) {
                        val mult = if (isBossBeaten) 0.90 else 0.95
                        damage = (damage * mult).toInt()
                    } else if (playerKarma <= -40) {
                        val mult = if (isBossBeaten) 1.15 else 1.10
                        damage = (damage * mult).toInt()
                        val doubleHitChance = if (isBossBeaten) 0.15 else 0.10
                        if (Math.random() < doubleHitChance) {
                            damage *= 2
                            Toast.makeText(this, R.string.combat_double_hit, Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                currentEnemyHp -= damage
                if (currentEnemyHp < 0) currentEnemyHp = 0
                refreshBars()
                Toast.makeText(this, getString(R.string.combat_use_skill_damage, skill.name, damage), Toast.LENGTH_SHORT).show()
            }
            EffectType.HEALING -> {
                val heal = (basePower * skill.damageMultiplier).toInt()
                currentPlayerHp += heal
                if (currentPlayerHp > maxPlayerHp) currentPlayerHp = maxPlayerHp
                refreshBars()
                Toast.makeText(this, getString(R.string.combat_use_skill_heal, skill.name, heal), Toast.LENGTH_SHORT).show()
            }
            EffectType.DEFENSE_BUFF -> {
                isPlayerDefending = true
                Toast.makeText(this, getString(R.string.combat_use_skill_defend, skill.name), Toast.LENGTH_SHORT).show()
            }
        }

        if (currentEnemyHp <= 0) {
            handleVictory()
        } else {
            ivEnemySprite.postDelayed(
                {
                    handleEnemyTurn()
                },
                1000
            )
        }
    }

    private fun setupCombat(regionId: String? = null) {
        val saveRepo = SaveRepository(this)
        val lastCharId = saveRepo.getLastCharacterId()
        playerCharacterId = lastCharId
        val allChars = saveRepo.getAllCharacters()
        val currentChar = allChars.find { it.id == lastCharId }
        isBossBeaten = currentChar?.completedQuests?.contains("quest_citadel_boss") == true
        isTutorialCompleted = currentChar?.completedQuests?.contains("quest_tutorial") == true
        tvPlayerName.text = currentChar?.name ?: getString(R.string.default_player_name)
        playerKarma = currentChar?.karma ?: 0
        isStartingChoiceMade = currentChar?.startingChoiceMade ?: true
        playerClass = currentChar?.characterClass ?: "warrior"

        isFemale = currentChar?.gender?.equals(getString(R.string.female), ignoreCase = true) == true
        val playerSpriteRes = getPlayerIdleSpriteRes()
        ivPlayerSprite.setImageResource(playerSpriteRes)

        val playerAnim = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.idle_float)
        val enemyAnim = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.idle_float)
        playerAnim.duration = 1500
        enemyAnim.duration = 1300
        ivPlayerSprite.startAnimation(playerAnim)
        ivEnemySprite.startAnimation(enemyAnim)

        playerLevel = currentChar?.level ?: 1
        playerXp = currentChar?.xp ?: 0
        tvPlayerLevel.text = getString(R.string.level_format, playerLevel)

        statStrength = currentChar?.strength ?: 10
        statMagic = currentChar?.magic ?: 10
        statVitality = currentChar?.vitality ?: 10
        statAgility = currentChar?.agility ?: 10

        setBonusStr = 0
        setBonusMag = 0
        setBonusAgi = 0
        setBonusDefMultiplier = 0.5
        setBonusFreeManaChance = 0.0
        setBonusEscapeChance = 0.5
        setBonusEvasionChance = 0.0

        currentChar?.let { player ->
            val equippedIds = listOfNotNull(
                player.equippedWeapon, player.equippedHelmet,
                player.equippedChestplate, player.equippedPants, player.equippedBoots,
            )
            val equippedItems = equippedIds.mapNotNull { ItemRegistry.getItemById(this, it) }

            statStrength += equippedItems.sumOf { it.strBonus }
            statMagic += equippedItems.sumOf { it.magBonus }
            statVitality += equippedItems.sumOf { it.vitBonus }
            statAgility += equippedItems.sumOf { it.agiBonus }

            val armorPieces = equippedItems.filter { it.type != ItemType.WEAPON }
            val setNames = armorPieces.mapNotNull { it.setName }.distinct()
            var activeSetBonus: String? = null

            if (armorPieces.size == 4 && setNames.size == 1) {
                val setName = setNames[0]
                val prefix = "${playerClass}_"
                if (setName.startsWith(prefix)) {
                    activeSetBonus = setName
                    val tier = setName.substringAfter('_').toIntOrNull() ?: 1
                    when (playerClass) {
                        "warrior" -> {
                            setBonusStr = tier * 5
                            setBonusDefMultiplier = 0.5 - (tier * 0.05)
                        }
                        "mage" -> {
                            setBonusMag = tier * 5
                            setBonusFreeManaChance = 0.5 + (tier * 0.05)
                        }
                        "rogue" -> {
                            setBonusAgi = tier * 5
                            setBonusEscapeChance = 0.5 + (tier * 0.05)
                            setBonusEvasionChance = tier * 0.05
                        }
                    }
                }
            }

            val baseMaxHp = 100 + (statVitality - 10) * 10
            val hpMultiplier = when {
                isTutorialCompleted && playerKarma >= 40 -> if (isBossBeaten) 1.15 else 1.10
                else -> 1.0
            }
            maxPlayerHp = (baseMaxHp * hpMultiplier).toInt()
            currentPlayerHp = maxPlayerHp

            maxPlayerMana = 50 + (statMagic - 10) * 5
            currentPlayerMana = maxPlayerMana

            refreshBars()
            displayCombatBuffs(activeSetBonus)
        }

        val enemy = when {
            isTutorialMode -> {
                Enemy(
                    getString(R.string.enemy_training_dummy),
                    50, 50, 2, R.drawable.enemy_training_dummy, R.drawable.bg_training_hall,
                    getString(R.string.skill_nudge),
                    4,
                    getString(R.string.skill_wobble),
                    6, 0, 10, 20
                )
            }
            isBossFight -> {
                Enemy(
                    getString(R.string.enemy_abyssal_overlord),
                    600, 600, 65, R.drawable.enemy_abyssal_overlord, R.drawable.bg_dark_citadel,
                    getString(R.string.skill_chaos_blade),
                    80,
                    getString(R.string.skill_soul_crush),
                    70,
                    50, 2000, 4000
                )
            }
            else -> {
                val region = regionId?.let { RegionRegistry.getRegionById(this, it) }
                val enemiesList = region?.possibleEnemies ?: RegionRegistry.getRegions(this)[0].possibleEnemies
                enemiesList.random()
            }
        }

        val prefs = getSharedPreferences("PathOfChoicePrefs", MODE_PRIVATE)
        val pityKey = "elite_pity_count_${playerCharacterId ?: "global"}"
        val nonEliteCount = prefs.getInt(pityKey, 0)
        val pityChance = 0.15 + (nonEliteCount * 0.05)
        val isElite = !isTutorialMode && !isBossFight && Math.random() < pityChance

        if (!isTutorialMode && !isBossFight) {
            if (!isElite) {
                prefs.edit().putInt(pityKey, nonEliteCount + 1).apply()
            }
        }

        val levelMultiplier = 1.0 + ((playerLevel - 1) / 10) * 0.5
        val eliteStatMultiplier = if (isElite) 2.0 else 1.0
        val eliteRewardMultiplier = if (isElite) 3.0 else 1.0

        val finalStatMultiplier = levelMultiplier * eliteStatMultiplier
        val finalRewardMultiplier = levelMultiplier * eliteRewardMultiplier

        currentEnemy = enemy.copy(
            name = if (isElite) getString(R.string.combat_elite_prefix, enemy.name) else enemy.name,
            maxHp = (enemy.maxHp * finalStatMultiplier).toInt(),
            currentHp = (enemy.maxHp * finalStatMultiplier).toInt(),
            attackDamage = (enemy.attackDamage * (if (isElite) 1.5 else levelMultiplier)).toInt(),
            skill1Damage = (enemy.skill1Damage * (if (isElite) 1.5 else levelMultiplier)).toInt(),
            skill2Damage = (enemy.skill2Damage * (if (isElite) 1.5 else levelMultiplier)).toInt(),
            healAmount = (enemy.healAmount * finalStatMultiplier).toInt(),
            goldReward = (enemy.goldReward * finalRewardMultiplier).toInt(),
            xpReward = (enemy.xpReward * finalRewardMultiplier).toInt(),
            isElite = isElite
        )

        val scaledEnemy = currentEnemy!!

        tvEnemyName.text = scaledEnemy.name
        maxEnemyHp = scaledEnemy.maxHp
        currentEnemyHp = scaledEnemy.currentHp
        enemyAttack = scaledEnemy.attackDamage

        refreshBars()

        val resName = resources.getResourceEntryName(scaledEnemy.imageResId)
        val eliteResId = if (scaledEnemy.isElite) {
            resources.getIdentifier("${resName}_elite", "drawable", packageName)
        } else 0
        val finalImageResId = if (eliteResId != 0) eliteResId else scaledEnemy.imageResId

        ivEnemySprite.setImageResource(finalImageResId)
        ivCombatBackground.setImageResource(scaledEnemy.backgroundResId)

        val bgmId = getCombatBgmResId(scaledEnemy.backgroundResId)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }

        val positions = mapPositions[scaledEnemy.backgroundResId] ?: defaultPositions

        val playerParams = ivPlayerSprite.layoutParams as ConstraintLayout.LayoutParams
        playerParams.horizontalBias = positions.playerHorizontalBias
        playerParams.verticalBias = positions.playerVerticalBias
        ivPlayerSprite.layoutParams = playerParams

        val enemyParams = ivEnemySprite.layoutParams as ConstraintLayout.LayoutParams
        enemyParams.horizontalBias = positions.enemyHorizontalBias
        enemyParams.verticalBias = positions.enemyVerticalBias
        ivEnemySprite.layoutParams = enemyParams

        if (isElite) {
            Toast.makeText(this, R.string.combat_elite_appeared, Toast.LENGTH_LONG).show()
        } else if (!isTutorialMode) {
            Toast.makeText(this, getString(R.string.combat_wild_appeared, scaledEnemy.name), Toast.LENGTH_SHORT).show()
        }
    }

    private fun setCombatButtonsEnabled(enabled: Boolean) {
        btnAttack.isEnabled = enabled
        btnSkills.isEnabled = enabled
        btnDefend.isEnabled = enabled
        btnItem.isEnabled = enabled
        btnEscape.isEnabled = enabled
    }

    private fun startTutorial() {
        setCombatButtonsEnabled(false)
        val dialogueView = findViewById<View>(R.id.layoutDialogue)
        val lines = listOf(
            DialogueLine(getString(R.string.instructor), getString(R.string.tutorial_intro_dialogue), R.drawable.enemy_training_dummy),
            DialogueLine(getString(R.string.instructor), getString(R.string.tutorial_attack_dialogue), getPlayerIdleSpriteRes()),
            DialogueLine(getString(R.string.instructor), getString(R.string.tutorial_skills_dialogue), getPlayerIdleSpriteRes()),
            DialogueLine(getString(R.string.instructor), getString(R.string.tutorial_defend_dialogue), getPlayerIdleSpriteRes()),
            DialogueLine(getString(R.string.instructor), getString(R.string.tutorial_item_dialogue), getPlayerIdleSpriteRes()),
            DialogueLine(getString(R.string.instructor), getString(R.string.tutorial_finish_dialogue), R.drawable.enemy_training_dummy)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            setCombatButtonsEnabled(true)
            if (isBossFight) {
                btnEscape.isEnabled = false
            }
        }
        dialogueManager.startDialogue(lines)
    }

    private fun showLegacyPathChoice() {
        isPlayerTurn = false

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.choice_legacy_path_title)
            .setMessage(R.string.choice_legacy_path_desc)
            .setPositiveButton(R.string.choice_paragon) { _, _ ->
                applyLegacyChoice(25, getString(R.string.choice_paragon_chosen))
            }
            .setNeutralButton(R.string.choice_wanderer) { _, _ ->
                applyLegacyChoice(0, getString(R.string.choice_wanderer_chosen))
            }
            .setNegativeButton(R.string.choice_renegade) { _, _ ->
                applyLegacyChoice(-25, getString(R.string.choice_renegade_chosen))
            }
            .setCancelable(false)
            .show()
    }

    private fun applyLegacyChoice(karmaChange: Int, message: String) {
        val saveRepo = SaveRepository(this)
        playerCharacterId?.let { id ->
            saveRepo.updateKarma(id, karmaChange, markChoiceMade = true)
        }

        playerKarma += karmaChange
        isStartingChoiceMade = true
        isPlayerTurn = true

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun handleVictory() {
        if (isBossFight) {
            showFinalBossVictoryDialogue()
            return
        }
        val enemy = currentEnemy ?: return
        if (enemy.isElite) {
            val prefs = getSharedPreferences("PathOfChoicePrefs", MODE_PRIVATE)
            val pityKey = "elite_pity_count_${playerCharacterId ?: "global"}"
            prefs.edit().putInt(pityKey, 0).apply()
        }
        val goldWon = enemy.goldReward
        val xpWon = enemy.xpReward

        val saveRepo = SaveRepository(this)
        val lastCharId = saveRepo.getLastCharacterId()
        val player = saveRepo.getAllCharacters().find { it.id == lastCharId }

        player?.let {
            var updatedPlayer = it

            val activeQuest = updatedPlayer.activeQuestId?.let { id -> QuestRegistry.getQuestById(this, id) }
            if (activeQuest != null) {
                val enemyName = enemy.name
                if (activeQuest.targetEnemies.contains(enemyName) && !updatedPlayer.activeQuestProgress.contains(enemyName)) {
                    val newProgress = updatedPlayer.activeQuestProgress.toMutableList().apply { add(enemyName) }
                    updatedPlayer = updatedPlayer.copy(activeQuestProgress = newProgress)

                    if (newProgress.containsAll(activeQuest.targetEnemies)) {
                        val newCompleted = updatedPlayer.completedQuests.toMutableList().apply { add(activeQuest.id) }
                        updatedPlayer = updatedPlayer.copy(
                            activeQuestId = null,
                            activeQuestProgress = emptyList(),
                            completedQuests = newCompleted,
                            gold = updatedPlayer.gold + activeQuest.rewardGold,
                            xp = updatedPlayer.xp + activeQuest.rewardXp
                        )
                        Toast.makeText(this, getString(R.string.quest_completed_toast, activeQuest.title), Toast.LENGTH_LONG).show()
                    } else {
                        saveRepo.saveCharacter(updatedPlayer)
                    }
                }
            }

            val levelUpResult = calculateLevelUp(updatedPlayer.level, updatedPlayer.xp, updatedPlayer.statPoints, xpWon) { lvl ->
                showLevelUpDialog(lvl)
            }

            val finalPlayer = updatedPlayer.copy(
                gold = updatedPlayer.gold + goldWon,
                level = levelUpResult.level,
                xp = levelUpResult.xp,
                statPoints = levelUpResult.statPoints,
                strength = updatedPlayer.strength + levelUpResult.bonusStr,
                magic = updatedPlayer.magic + levelUpResult.bonusMag,
                vitality = updatedPlayer.vitality + levelUpResult.bonusVit,
                agility = updatedPlayer.agility + levelUpResult.bonusAgi
            )
            saveRepo.saveCharacter(finalPlayer)
        }

        Toast.makeText(this, getString(R.string.enemy_defeated), Toast.LENGTH_SHORT).show()
        Toast.makeText(this, getString(R.string.gold_reward_message, goldWon), Toast.LENGTH_SHORT).show()
        Toast.makeText(this, getString(R.string.xp_reward_message, xpWon), Toast.LENGTH_LONG).show()
        finish()
    }

    private fun showLevelUpDialog(level: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.level_up_title)
            .setMessage(getString(R.string.level_up_message, level))
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    private fun showTutorialKarmaChoice() {
        isPlayerTurn = false

        tvKarmaChoiceTitle.text = getString(R.string.choice_final_dummy_title)
        tvKarmaChoiceDesc.text = getString(R.string.choice_final_dummy_desc)

        btnKarmaParagon.text = getString(R.string.choice_mercy)
        btnKarmaParagon.setOnClickListener {
            overlayKarmaChoice.visibility = View.GONE
            finalizeTutorial(25, getString(R.string.choice_mercy_msg))
        }

        btnKarmaNeutral.text = getString(R.string.choice_ignore)
        btnKarmaNeutral.setOnClickListener {
            overlayKarmaChoice.visibility = View.GONE
            finalizeTutorial(0, getString(R.string.choice_ignore_msg))
        }

        btnKarmaRenegade.text = getString(R.string.choice_destroy)
        btnKarmaRenegade.setOnClickListener {
            overlayKarmaChoice.visibility = View.GONE
            finalizeTutorial(-25, getString(R.string.choice_destroy_msg))
        }

        overlayKarmaChoice.visibility = View.VISIBLE
    }

    private fun showFinalBossVictoryDialogue() {
        val dialogueView = findViewById<View>(R.id.layoutDialogue)
        val saveRepo = SaveRepository(this)
        val lastCharId = saveRepo.getLastCharacterId()
        val player = saveRepo.getAllCharacters().find { it.id == lastCharId }
        val playerName = player?.name ?: "Hero"

        val lines = listOf(
            DialogueLine(getString(R.string.enemy_abyssal_overlord), getString(R.string.combat_final_victory_line1), R.drawable.enemy_abyssal_overlord),
            DialogueLine(playerName, getString(R.string.combat_final_victory_line2), getPlayerIdleSpriteRes()),
            DialogueLine(getString(R.string.enemy_abyssal_overlord), getString(R.string.combat_final_victory_line3), R.drawable.enemy_abyssal_overlord)
        )

        val dialogueManager = DialogueManager(dialogueView) {
            showFinalBossKarmaChoice()
        }
        dialogueManager.startDialogue(lines)
    }

    private fun showFinalBossKarmaChoice() {
        isPlayerTurn = false

        tvKarmaChoiceTitle.text = getString(R.string.combat_citadel_fate_title)
        tvKarmaChoiceDesc.text = getString(R.string.combat_citadel_fate_desc)

        btnKarmaParagon.text = getString(R.string.combat_purify_core)
        btnKarmaParagon.setOnClickListener {
            overlayKarmaChoice.visibility = View.GONE
            finalizeFinalBossFight(50, getString(R.string.combat_purify_msg))
        }

        btnKarmaNeutral.text = getString(R.string.combat_abandon_core)
        btnKarmaNeutral.setOnClickListener {
            overlayKarmaChoice.visibility = View.GONE
            finalizeFinalBossFight(0, getString(R.string.combat_abandon_msg))
        }

        btnKarmaRenegade.text = getString(R.string.combat_claim_core)
        btnKarmaRenegade.setOnClickListener {
            overlayKarmaChoice.visibility = View.GONE
            finalizeFinalBossFight(-50, getString(R.string.combat_claim_msg))
        }

        overlayKarmaChoice.visibility = View.VISIBLE
    }

    private fun finalizeFinalBossFight(karmaChange: Int, choiceMessage: String) {
        val saveRepo = SaveRepository(this)
        val lastCharId = saveRepo.getLastCharacterId()
        val player = saveRepo.getAllCharacters().find { it.id == lastCharId }

        player?.let {
            val enemy = currentEnemy ?: return
            val goldWon = enemy.goldReward
            val xpWon = enemy.xpReward

            val newCompleted = it.completedQuests.toMutableList().apply {
                if (!contains("quest_citadel_boss")) add("quest_citadel_boss")
            }

            val levelUpResult = calculateLevelUp(it.level, it.xp, it.statPoints, xpWon)

            val finalPlayer = it.copy(
                karma = it.karma + karmaChange,
                gold = it.gold + goldWon,
                level = levelUpResult.level,
                xp = levelUpResult.xp,
                statPoints = levelUpResult.statPoints,
                strength = it.strength + levelUpResult.bonusStr,
                magic = it.magic + levelUpResult.bonusMag,
                vitality = it.vitality + levelUpResult.bonusVit,
                agility = it.agility + levelUpResult.bonusAgi,
                completedQuests = newCompleted,
                activeQuestId = null,
                activeQuestProgress = emptyList()
            )
            saveRepo.saveCharacter(finalPlayer)

            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.combat_victory_concluded)
                .setMessage(getString(R.string.combat_victory_summary, choiceMessage, goldWon, xpWon, levelUpResult.level))
                .setPositiveButton(R.string.combat_finish_game) { _, _ ->
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun finalizeTutorial(karmaChange: Int, message: String) {

        val saveRepo = SaveRepository(this)
        val enemy = currentEnemy
        val goldWon = enemy?.goldReward ?: 0
        val xpWon = enemy?.xpReward ?: 0

        playerCharacterId?.let { id ->
            val characters = saveRepo.getAllCharacters()
            val character = characters.find { it.id == id }
            character?.let {
                val levelUpResult = calculateLevelUp(it.level, it.xp, it.statPoints, xpWon)
                val newCompleted = it.completedQuests.toMutableList().apply {
                    if (!contains("quest_tutorial")) add("quest_tutorial")
                }
                val updatedChar = it.copy(
                    karma = it.karma + karmaChange,
                    startingChoiceMade = true,
                    completedQuests = newCompleted,
                    activeQuestId = null,
                    gold = it.gold + goldWon,
                    level = levelUpResult.level,
                    xp = levelUpResult.xp,
                    statPoints = levelUpResult.statPoints,
                    strength = it.strength + levelUpResult.bonusStr,
                    magic = it.magic + levelUpResult.bonusMag,
                    vitality = it.vitality + levelUpResult.bonusVit,
                    agility = it.agility + levelUpResult.bonusAgi
                )
                saveRepo.saveCharacter(updatedChar)
            }
        }
        saveRepo.setTutorialCompleted(playerCharacterId, completed = true)

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        if (goldWon > 0) {
            Toast.makeText(this, getString(R.string.gold_reward_message, goldWon), Toast.LENGTH_SHORT).show()
        }
        if (xpWon > 0) {
            Toast.makeText(this, getString(R.string.xp_reward_message, xpWon), Toast.LENGTH_SHORT).show()
        }

        val intent = Intent(this, VillageActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun handlePlayerAttack() {
        isPlayerTurn = false
        isPlayerDefending = false

        performNormalAttackEffect()

        val karmaBonus = if (isTutorialCompleted && playerKarma < -20) 5 else 0
        var damage = 20 + karmaBonus + (statStrength + buffStrength + setBonusStr) / 2

        if (isEnemyDefending) {
            damage = (damage * 0.5).toInt()
            isEnemyDefending = false
            Toast.makeText(this, getString(R.string.combat_enemy_reduced_damage, currentEnemy?.name), Toast.LENGTH_SHORT).show()
        }

        if (isTutorialCompleted) {
            if (playerKarma >= 40) {
                val mult = if (isBossBeaten) 0.90 else 0.95
                damage = (damage * mult).toInt()
            } else if (playerKarma <= -40) {
                val mult = if (isBossBeaten) 1.15 else 1.10
                damage = (damage * mult).toInt()
                val doubleHitChance = if (isBossBeaten) 0.15 else 0.10
                if (Math.random() < doubleHitChance) {
                    damage *= 2
                    Toast.makeText(this, R.string.combat_double_hit, Toast.LENGTH_SHORT).show()
                }
            }
        }

        currentEnemyHp -= damage
        if (currentEnemyHp < 0) currentEnemyHp = 0

        refreshBars()

        if (currentEnemyHp <= 0) {
            if (isTutorialMode) {
                showTutorialKarmaChoice()
            } else {
                handleVictory()
            }
        } else {
            Toast.makeText(this, getString(R.string.combat_player_dealt_damage, damage), Toast.LENGTH_SHORT).show()

            ivEnemySprite.postDelayed(
                {
                    handleEnemyTurn()
                },
                1000
            )
        }
    }

    private fun handlePlayerDefend() {
        isPlayerTurn = false
        isPlayerDefending = true
        Toast.makeText(this, R.string.combat_player_take_stance, Toast.LENGTH_SHORT).show()

        ivPlayerSprite.setImageResource(getPlayerActionSpriteRes("defend"))

        ivEnemySprite.postDelayed({
            handleEnemyTurn()
        }, 1000)
    }

    private fun handleEnemyTurn() {
        val enemy = currentEnemy ?: return

        val action = if (currentEnemyHp < maxEnemyHp * 0.3) {

            when ((0..100).random()) {
                in 0..40 -> "HEAL"
                in 41..70 -> "DEFEND"
                in 71..85 -> "SKILL1"
                else -> "ATTACK"
            }
        } else {

            when ((0..100).random()) {
                in 0..50 -> "ATTACK"
                in 51..70 -> "SKILL1"
                in 71..85 -> "SKILL2"
                else -> "DEFEND"
            }
        }

        var damageToPlayer = 0
        var message = ""

        when (action) {
            "ATTACK" -> {
                damageToPlayer = enemy.attackDamage
                message = getString(R.string.combat_enemy_attacks, enemy.name, damageToPlayer)
            }
            "SKILL1" -> {
                damageToPlayer = enemy.skill1Damage
                message = getString(R.string.combat_enemy_use_skill, enemy.name, enemy.skill1Name, damageToPlayer)
            }
            "SKILL2" -> {
                damageToPlayer = enemy.skill2Damage
                message = getString(R.string.combat_enemy_use_skill, enemy.name, enemy.skill2Name, damageToPlayer)
            }
            "DEFEND" -> {
                isEnemyDefending = true
                message = getString(R.string.combat_enemy_take_stance, enemy.name)
            }
            "HEAL" -> {
                currentEnemyHp += enemy.healAmount
                if (currentEnemyHp > maxEnemyHp) currentEnemyHp = maxEnemyHp
                refreshBars()
                message = getString(R.string.combat_enemy_heals, enemy.name, enemy.healAmount)
            }
        }

        if (damageToPlayer > 0) {

            if (Math.random() < setBonusEvasionChance) {
                Toast.makeText(this, R.string.combat_player_evasion, Toast.LENGTH_SHORT).show()
                isPlayerDefending = false
                ivPlayerSprite.setImageResource(getPlayerIdleSpriteRes())
                skillCooldowns.forEach { (id, turns) ->
                    if (turns > 0) skillCooldowns[id] = turns - 1
                }
                isPlayerTurn = true
                return@handleEnemyTurn
            }

            if (isPlayerDefending) {
                damageToPlayer = (damageToPlayer * setBonusDefMultiplier).toInt()
                isPlayerDefending = false
                Toast.makeText(this, R.string.combat_player_reduced_damage, Toast.LENGTH_SHORT).show()
            }

            val finalDamage = (damageToPlayer * when {
                isTutorialCompleted && playerKarma >= 40 -> if (isBossBeaten) 0.85 else 0.90
                isTutorialCompleted && playerKarma <= -40 -> if (isBossBeaten) 1.10 else 1.05
                else -> 1.0
            }).toInt()

            currentPlayerHp -= finalDamage
            if (currentPlayerHp < 0) currentPlayerHp = 0
            refreshBars()
        }

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

        if (currentPlayerHp <= 0) {
            Toast.makeText(this, R.string.combat_player_defeated, Toast.LENGTH_LONG).show()
            finish()
        } else {

            isPlayerDefending = false
            ivPlayerSprite.setImageResource(getPlayerIdleSpriteRes())

            skillCooldowns.forEach { (id, turns) ->
                if (turns > 0) skillCooldowns[id] = turns - 1
            }

            isPlayerTurn = true
        }
    }

    private fun getPlayerActionSpriteRes(action: String): Int {
        val classPrefix = when (playerClass.lowercase()) {
            "warrior" -> "char_knight"
            "mage" -> "char_mage"
            "rogue" -> "char_rogue"
            else -> "char_knight"
        }
        val genderSuffix = if (isFemale) "f" else "m"
        val resName = "${classPrefix}_${genderSuffix}_${action}"
        val resId = resources.getIdentifier(resName, "drawable", packageName)
        return if (resId != 0) resId else getPlayerIdleSpriteRes()
    }

    private fun performNormalAttackEffect() {
        val attackSprite = getPlayerActionSpriteRes("attack")
        ivPlayerSprite.setImageResource(attackSprite)
        animatePlayerAttack {
            ivPlayerSprite.setImageResource(getPlayerIdleSpriteRes())
        }
    }

    private fun getPlayerIdleSpriteRes(): Int {
        return when (playerClass.lowercase()) {
            "warrior" -> if (isFemale) R.drawable.char_knight_f else R.drawable.char_knight_m
            "mage" -> if (isFemale) R.drawable.char_mage_f else R.drawable.char_mage_m
            "rogue" -> if (isFemale) R.drawable.char_rogue_f else R.drawable.char_rogue_m
            else -> R.drawable.char_knight_m
        }
    }

    private fun getPlayerSkillSpriteRes(skillId: String): Int {
        val classPrefix = when (playerClass.lowercase()) {
            "warrior" -> "char_knight"
            "mage" -> "char_mage"
            "rogue" -> "char_rogue"
            else -> "char_knight"
        }
        val genderSuffix = if (isFemale) "f" else "m"
        val skillSuffix = when (skillId) {
            "warrior_strike" -> "powerstrike"
            "shield_bash" -> "shieldbash"
            "fireball" -> "fireball"
            "heal_light" -> "lesserheal"
            "backstab" -> "backstab"
            "quick_shot" -> "quickshot"
            else -> ""
        }
        if (skillSuffix.isEmpty()) return getPlayerIdleSpriteRes()
        val resName = "${classPrefix}_${genderSuffix}_${skillSuffix}"
        val resId = resources.getIdentifier(resName, "drawable", packageName)
        return if (resId != 0) resId else getPlayerIdleSpriteRes()
    }

    private fun animatePlayerAttack(onComplete: () -> Unit) {
        val originalX = ivPlayerSprite.translationX

        ivPlayerSprite.animate()
            .translationX(originalX + 150f)
            .setDuration(150)
            .withEndAction {

                ivPlayerSprite.animate()
                    .translationX(originalX)
                    .setDuration(250)
                    .withEndAction {
                        onComplete()
                    }
                    .start()
            }
            .start()

        val enemyOriginalX = ivEnemySprite.translationX
        ivEnemySprite.animate()
            .translationX(enemyOriginalX + 50f)
            .setDuration(100)
            .withEndAction {
                ivEnemySprite.animate()
                    .translationX(enemyOriginalX)
                    .setDuration(150)
                    .start()
            }
            .start()
    }

    private fun performSkillCastEffect(skillId: String) {
        val skillSprite = getPlayerSkillSpriteRes(skillId)
        ivPlayerSprite.setImageResource(skillSprite)

        animatePlayerAttack {

            ivPlayerSprite.setImageResource(getPlayerIdleSpriteRes())
        }
    }

    private fun displayCombatBuffs(activeSetBonus: String?) {
        llPlayerBuffs.removeAllViews()

        if (isTutorialCompleted) {
            if (playerKarma >= 40) {
                val name = getString(R.string.buff_paragon_name) + if (isBossBeaten) " II" else " I"
                val desc = if (isBossBeaten) getString(R.string.buff_paragon_tier2_desc) else getString(R.string.buff_paragon_desc)
                val badge = createBuffBadge(
                    name,
                    android.graphics.Color.parseColor("#B300838F"),
                    desc
                )
                llPlayerBuffs.addView(badge)
            } else if (playerKarma <= -40) {
                val name = getString(R.string.buff_renegade_name) + if (isBossBeaten) " II" else " I"
                val desc = if (isBossBeaten) getString(R.string.buff_renegade_tier2_desc) else getString(R.string.buff_renegade_desc)
                val badge = createBuffBadge(
                    name,
                    android.graphics.Color.parseColor("#B3C21B3C"),
                    desc
                )
                llPlayerBuffs.addView(badge)
            }
        }

        if (activeSetBonus != null) {
            if (activeSetBonus.startsWith("warrior_")) {
                val badge = createBuffBadge(
                    getString(R.string.buff_war_set_name),
                    android.graphics.Color.parseColor("#B3D84315"),
                    getString(R.string.buff_war_set_desc, setBonusStr)
                )
                llPlayerBuffs.addView(badge)
            } else if (activeSetBonus.startsWith("mage_")) {
                val badge = createBuffBadge(
                    getString(R.string.buff_mage_set_name),
                    android.graphics.Color.parseColor("#B36A1B9A"),
                    getString(R.string.buff_mage_set_desc, setBonusMag, (setBonusFreeManaChance * 100).toInt())
                )
                llPlayerBuffs.addView(badge)
            } else if (activeSetBonus.startsWith("rogue_")) {
                val badge = createBuffBadge(
                    getString(R.string.buff_rogue_set_name),
                    android.graphics.Color.parseColor("#B32E7D32"),
                    getString(R.string.buff_rogue_set_desc, setBonusAgi, (setBonusEvasionChance * 100).toInt(), (setBonusEscapeChance * 100).toInt())
                )
                llPlayerBuffs.addView(badge)
            }
        }

        llPlayerBuffs.visibility = if (llPlayerBuffs.childCount > 0) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun createBuffBadge(text: String, bgColor: Int, description: String): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 8f
        tv.setTextColor(android.graphics.Color.WHITE)
        tv.setTypeface(null, android.graphics.Typeface.BOLD)
        tv.setPadding(dpToPx(6), dpToPx(3), dpToPx(6), dpToPx(3))

        val gd = android.graphics.drawable.GradientDrawable()
        gd.setColor(bgColor)
        gd.cornerRadius = dpToPx(8).toFloat()
        tv.background = gd

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(dpToPx(3), 0, dpToPx(3), 0)
        tv.layoutParams = params

        tv.setOnClickListener {
            Toast.makeText(this, description, Toast.LENGTH_SHORT).show()
        }
        return tv
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun calculateLevelUp(
        currentLevel: Int,
        currentXp: Int,
        currentStatPoints: Int,
        xpGained: Int,
        onLevelUp: (Int) -> Unit = {}
    ): LevelUpResult {
        var level = currentLevel
        var xp = currentXp + xpGained
        var statPoints = currentStatPoints
        var bonusStr = 0
        var bonusMag = 0
        var bonusVit = 0
        var bonusAgi = 0

        while (xp >= level * 100 && level < 100) {
            xp -= level * 100
            level++
            statPoints += 5

            if (level % 10 == 0) {
                bonusStr += 2
                bonusMag += 2
                bonusVit += 2
                bonusAgi += 2
            }
            onLevelUp(level)
        }

        return LevelUpResult(level, xp, statPoints, bonusStr, bonusMag, bonusVit, bonusAgi)
    }

    private data class LevelUpResult(
        val level: Int,
        val xp: Int,
        val statPoints: Int,
        val bonusStr: Int,
        val bonusMag: Int,
        val bonusVit: Int,
        val bonusAgi: Int
    )
}

data class BattlerPositions(
    val playerHorizontalBias: Float,
    val playerVerticalBias: Float,
    val enemyHorizontalBias: Float,
    val enemyVerticalBias: Float
)
