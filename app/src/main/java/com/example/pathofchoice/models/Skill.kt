package com.example.pathofchoice.models

data class Skill(
    val id: String,
    val name: String,
    val description: String,
    val manaCost: Int,
    val damageMultiplier: Double,
    val statType: StatType,
    val effectType: EffectType,
    val cooldown: Int = 0
)

enum class StatType {
    STRENGTH,
    MAGIC
}

enum class EffectType {
    DAMAGE,
    HEALING,
    DEFENSE_BUFF
}
