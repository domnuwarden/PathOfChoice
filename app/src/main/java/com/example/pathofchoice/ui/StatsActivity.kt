package com.example.pathofchoice.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.pathofchoice.R
import com.example.pathofchoice.data.SaveRepository
import com.example.pathofchoice.models.CharacterData
import com.example.pathofchoice.util.MusicManager

class StatsActivity : AppCompatActivity() {

    private lateinit var saveRepository: SaveRepository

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
    private lateinit var tvAvailablePoints: TextView
    private lateinit var tvStatStr: TextView
    private lateinit var tvStatMag: TextView
    private lateinit var tvStatVit: TextView
    private lateinit var tvStatAgi: TextView

    private lateinit var tvPlayerLevel: TextView
    private lateinit var tvPlayerGold: TextView
    private lateinit var tvPlayerXp: TextView

    private var currentPlayer: CharacterData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        saveRepository = SaveRepository(this)

        tvAvailablePoints = findViewById(R.id.tvAvailablePoints)
        tvStatStr = findViewById(R.id.tvStatStr)
        tvStatMag = findViewById(R.id.tvStatMag)
        tvStatVit = findViewById(R.id.tvStatVit)
        tvStatAgi = findViewById(R.id.tvStatAgi)

        tvPlayerLevel = findViewById(R.id.tvPlayerLevel)
        tvPlayerGold = findViewById(R.id.tvPlayerGold)
        tvPlayerXp = findViewById(R.id.tvPlayerXp)

        findViewById<Button>(R.id.btnUpgradeStr).setOnClickListener { upgradeStat("STR") }
        findViewById<Button>(R.id.btnUpgradeMag).setOnClickListener { upgradeStat("MAG") }
        findViewById<Button>(R.id.btnUpgradeVit).setOnClickListener { upgradeStat("VIT") }
        findViewById<Button>(R.id.btnUpgradeAgi).setOnClickListener { upgradeStat("AGI") }

        loadPlayerData()
    }

    private fun loadPlayerData() {
        val lastCharId = saveRepository.getLastCharacterId()
        val allChars = saveRepository.getAllCharacters()
        currentPlayer = allChars.find { it.id == lastCharId }
        updateUI()
    }

    private fun updateUI() {
        currentPlayer?.let { player ->
            tvPlayerLevel.text = getString(R.string.stats_level_title, player.level)
            tvPlayerGold.text = getString(R.string.gold_format, player.gold)
            tvPlayerXp.text = getString(R.string.bar_format, player.xp, player.level * 100)

            tvAvailablePoints.text = getString(R.string.stat_points_available, player.statPoints)
            tvStatStr.text = getString(R.string.stat_strength, player.strength)
            tvStatMag.text = getString(R.string.stat_magic, player.magic)
            tvStatVit.text = getString(R.string.stat_vitality, player.vitality)
            tvStatAgi.text = getString(R.string.stat_agility, player.agility)

            val hasPoints = player.statPoints > 0
            findViewById<Button>(R.id.btnUpgradeStr).isEnabled = hasPoints
            findViewById<Button>(R.id.btnUpgradeMag).isEnabled = hasPoints
            findViewById<Button>(R.id.btnUpgradeVit).isEnabled = hasPoints
            findViewById<Button>(R.id.btnUpgradeAgi).isEnabled = hasPoints
        }
    }

    private fun upgradeStat(stat: String) {
        currentPlayer?.let { player ->
            if (player.statPoints > 0) {
                val updatedPlayer = when (stat) {
                    "STR" -> player.copy(strength = player.strength + 1, statPoints = player.statPoints - 1)
                    "MAG" -> player.copy(magic = player.magic + 1, statPoints = player.statPoints - 1)
                    "VIT" -> player.copy(vitality = player.vitality + 1, statPoints = player.statPoints - 1)
                    "AGI" -> player.copy(agility = player.agility + 1, statPoints = player.statPoints - 1)
                    else -> player
                }
                saveRepository.saveCharacter(updatedPlayer)
                currentPlayer = updatedPlayer
                updateUI()
            }
        }
    }
}
