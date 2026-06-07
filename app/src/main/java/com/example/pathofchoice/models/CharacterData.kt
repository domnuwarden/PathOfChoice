package com.example.pathofchoice.models

data class CharacterData(
    val id: String = "",
    val name: String = "",
    val gender: String = "",
    val characterClass: String = "warrior",
    val level: Int = 1,
    val xp: Int = 0,
    val statPoints: Int = 0,
    val karma: Int = 0,
    val startingChoiceMade: Boolean = false,
    val gold: Int = 100,
    val inventory: List<String> = emptyList(),
    val chestInventory: List<String> = emptyList(),

    val strength: Int = 10,
    val magic: Int = 10,
    val vitality: Int = 10,
    val agility: Int = 10,

    val equippedWeapon: String? = null,
    val equippedHelmet: String? = null,
    val equippedChestplate: String? = null,
    val equippedPants: String? = null,
    val equippedBoots: String? = null,

    val activeQuestId: String? = null,
    val activeSideQuestId: String? = null,
    val completedQuests: List<String> = emptyList(),
    val activeQuestProgress: List<String> = emptyList()
)
