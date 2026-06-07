package com.example.pathofchoice.models

data class Item(
    val id: String,
    val name: String,
    val description: String,
    val type: ItemType,
    val price: Int,
    val strBonus: Int = 0,
    val magBonus: Int = 0,
    val vitBonus: Int = 0,
    val agiBonus: Int = 0,
    val effectValue: Int = 0,
    val requiredClass: String? = null,
    val minLevel: Int = 1,
    val setName: String? = null
)

enum class ItemType {
    HEALING,
    MANA,
    POWER_UP,
    OTHER,
    WEAPON,
    HELMET,
    CHESTPLATE,
    PANTS,
    BOOTS
}
