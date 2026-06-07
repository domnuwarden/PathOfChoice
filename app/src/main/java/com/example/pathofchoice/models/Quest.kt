package com.example.pathofchoice.models

data class Quest(
    val id: String,
    val title: String,
    val description: String,
    val targetObjective: String,
    val requiredLevel: Int = 1,
    val rewardGold: Int = 0,
    val rewardXp: Int = 0,
    val prereqQuestId: String? = null,
    val targetEnemies: List<String> = emptyList()
)
