package com.example.pathofchoice.data

import android.content.Context
import com.example.pathofchoice.R
import com.example.pathofchoice.models.Item
import com.example.pathofchoice.models.ItemType

object ItemRegistry {
    fun getItems(context: Context): List<Item> {
        return listOf(

            Item("hp_potion_1", context.getString(R.string.item_hp_potion), context.getString(R.string.item_hp_potion_1_desc), ItemType.HEALING, 25, effectValue = 50, minLevel = 1),
            Item("mana_potion_1", context.getString(R.string.item_mana_potion), context.getString(R.string.item_mana_potion_1_desc), ItemType.MANA, 20, effectValue = 25, minLevel = 1),
            Item("smoke_bomb_1", context.getString(R.string.item_smoke_bomb), context.getString(R.string.item_smoke_bomb_1_desc), ItemType.OTHER, 30, effectValue = 100, minLevel = 1),
            Item("strength_potion_1", context.getString(R.string.item_strength_potion), context.getString(R.string.item_strength_potion_1_desc), ItemType.POWER_UP, 40, effectValue = 5, minLevel = 1),
            Item("magic_potion_1", context.getString(R.string.item_magic_potion), context.getString(R.string.item_magic_potion_1_desc), ItemType.POWER_UP, 40, effectValue = 5, minLevel = 1),

            Item("hp_potion_2", context.getString(R.string.item_hp_potion_2), context.getString(R.string.item_hp_potion_2_desc), ItemType.HEALING, 100, effectValue = 150, minLevel = 10),
            Item("mana_potion_2", context.getString(R.string.item_mana_potion_2), context.getString(R.string.item_mana_potion_2_desc), ItemType.MANA, 80, effectValue = 75, minLevel = 10),
            Item("smoke_bomb_2", context.getString(R.string.item_smoke_bomb_2), context.getString(R.string.item_smoke_bomb_2_desc), ItemType.OTHER, 100, effectValue = 100, minLevel = 10),
            Item("strength_potion_2", context.getString(R.string.item_strength_potion_2), context.getString(R.string.item_strength_potion_2_desc), ItemType.POWER_UP, 160, effectValue = 15, minLevel = 10),
            Item("magic_potion_2", context.getString(R.string.item_magic_potion_2), context.getString(R.string.item_magic_potion_2_desc), ItemType.POWER_UP, 160, effectValue = 15, minLevel = 10),

            Item("war_helmet_1", context.getString(R.string.item_war_helmet_1), context.getString(R.string.item_war_helmet_1_desc), ItemType.HELMET, 100, vitBonus = 2, requiredClass = "warrior", minLevel = 1, setName = "warrior_1"),
            Item("war_chest_1", context.getString(R.string.item_war_chest_1), context.getString(R.string.item_war_chest_1_desc), ItemType.CHESTPLATE, 200, vitBonus = 5, requiredClass = "warrior", minLevel = 1, setName = "warrior_1"),
            Item("war_pants_1", context.getString(R.string.item_war_pants_1), context.getString(R.string.item_war_pants_1_desc), ItemType.PANTS, 150, vitBonus = 3, requiredClass = "warrior", minLevel = 1, setName = "warrior_1"),
            Item("war_boots_1", context.getString(R.string.item_war_boots_1), context.getString(R.string.item_war_boots_1_desc), ItemType.BOOTS, 80, vitBonus = 2, requiredClass = "warrior", minLevel = 1, setName = "warrior_1"),
            Item("war_sword_1", context.getString(R.string.item_war_sword_1), context.getString(R.string.item_war_sword_1_desc), ItemType.WEAPON, 150, strBonus = 5, requiredClass = "warrior", minLevel = 1),

            Item("war_helmet_2", context.getString(R.string.item_war_helmet_2), context.getString(R.string.item_war_helmet_2_desc), ItemType.HELMET, 500, vitBonus = 8, strBonus = 2, requiredClass = "warrior", minLevel = 10, setName = "warrior_2"),
            Item("war_chest_2", context.getString(R.string.item_war_chest_2), context.getString(R.string.item_war_chest_2_desc), ItemType.CHESTPLATE, 1000, vitBonus = 15, strBonus = 5, requiredClass = "warrior", minLevel = 10, setName = "warrior_2"),
            Item("war_pants_2", context.getString(R.string.item_war_pants_2), context.getString(R.string.item_war_pants_2_desc), ItemType.PANTS, 750, vitBonus = 10, requiredClass = "warrior", minLevel = 10, setName = "warrior_2"),
            Item("war_boots_2", context.getString(R.string.item_war_boots_2), context.getString(R.string.item_war_boots_2_desc), ItemType.BOOTS, 400, vitBonus = 6, requiredClass = "warrior", minLevel = 10, setName = "warrior_2"),
            Item("war_sword_2", context.getString(R.string.item_war_sword_2), context.getString(R.string.item_war_sword_2_desc), ItemType.WEAPON, 800, strBonus = 15, requiredClass = "warrior", minLevel = 10),

            Item("mag_hat_1", context.getString(R.string.item_mag_hat_1), context.getString(R.string.item_mag_hat_1_desc), ItemType.HELMET, 100, magBonus = 3, requiredClass = "mage", minLevel = 1, setName = "mage_1"),
            Item("mag_robe_1", context.getString(R.string.item_mag_robe_1), context.getString(R.string.item_mag_robe_1_desc), ItemType.CHESTPLATE, 200, magBonus = 6, requiredClass = "mage", minLevel = 1, setName = "mage_1"),
            Item("mag_pants_1", context.getString(R.string.item_mag_pants_1), context.getString(R.string.item_mag_pants_1_desc), ItemType.PANTS, 150, magBonus = 4, requiredClass = "mage", minLevel = 1, setName = "mage_1"),
            Item("mag_sandals_1", context.getString(R.string.item_mag_sandals_1), context.getString(R.string.item_mag_sandals_1_desc), ItemType.BOOTS, 80, magBonus = 2, requiredClass = "mage", minLevel = 1, setName = "mage_1"),
            Item("mag_staff_1", context.getString(R.string.item_mag_staff_1), context.getString(R.string.item_mag_staff_1_desc), ItemType.WEAPON, 150, magBonus = 8, requiredClass = "mage", minLevel = 1),

            Item("mag_hat_2", context.getString(R.string.item_mag_hat_2), context.getString(R.string.item_mag_hat_2_desc), ItemType.HELMET, 500, magBonus = 10, vitBonus = 2, requiredClass = "mage", minLevel = 10, setName = "mage_2"),
            Item("mag_robe_2", context.getString(R.string.item_mag_robe_2), context.getString(R.string.item_mag_robe_2_desc), ItemType.CHESTPLATE, 1000, magBonus = 20, vitBonus = 5, requiredClass = "mage", minLevel = 10, setName = "mage_2"),
            Item("mag_pants_2", context.getString(R.string.item_mag_pants_2), context.getString(R.string.item_mag_pants_2_desc), ItemType.PANTS, 750, magBonus = 12, requiredClass = "mage", minLevel = 10, setName = "mage_2"),
            Item("mag_sandals_2", context.getString(R.string.item_mag_sandals_2), context.getString(R.string.item_mag_sandals_2_desc), ItemType.BOOTS, 400, magBonus = 8, agiBonus = 5, requiredClass = "mage", minLevel = 10, setName = "mage_2"),
            Item("mag_staff_2", context.getString(R.string.item_mag_staff_2), context.getString(R.string.item_mag_staff_2_desc), ItemType.WEAPON, 800, magBonus = 25, requiredClass = "mage", minLevel = 10),

            Item("rog_hood_1", context.getString(R.string.item_rog_hood_1), context.getString(R.string.item_rog_hood_1_desc), ItemType.HELMET, 100, agiBonus = 3, requiredClass = "rogue", minLevel = 1, setName = "rogue_1"),
            Item("rog_tunic_1", context.getString(R.string.item_rog_tunic_1), context.getString(R.string.item_rog_tunic_1_desc), ItemType.CHESTPLATE, 200, agiBonus = 5, requiredClass = "rogue", minLevel = 1, setName = "rogue_1"),
            Item("rog_leggings_1", context.getString(R.string.item_rog_leggings_1), context.getString(R.string.item_rog_leggings_1_desc), ItemType.PANTS, 150, agiBonus = 4, requiredClass = "rogue", minLevel = 1, setName = "rogue_1"),
            Item("rog_boots_1", context.getString(R.string.item_rog_boots_1), context.getString(R.string.item_rog_boots_1_desc), ItemType.BOOTS, 80, agiBonus = 3, requiredClass = "rogue", minLevel = 1, setName = "rogue_1"),
            Item("rog_daggers_1", context.getString(R.string.item_rog_daggers_1), context.getString(R.string.item_rog_daggers_1_desc), ItemType.WEAPON, 150, strBonus = 3, agiBonus = 4, requiredClass = "rogue", minLevel = 1),

            Item("rog_hood_2", context.getString(R.string.item_rog_hood_2), context.getString(R.string.item_rog_hood_2_desc), ItemType.HELMET, 500, agiBonus = 10, strBonus = 2, requiredClass = "rogue", minLevel = 10, setName = "rogue_2"),
            Item("rog_tunic_2", context.getString(R.string.item_rog_tunic_2), context.getString(R.string.item_rog_tunic_2_desc), ItemType.CHESTPLATE, 1000, agiBonus = 18, strBonus = 5, requiredClass = "rogue", minLevel = 10, setName = "rogue_2"),
            Item("rog_leggings_2", context.getString(R.string.item_rog_leggings_2), context.getString(R.string.item_rog_leggings_2_desc), ItemType.PANTS, 750, agiBonus = 12, requiredClass = "rogue", minLevel = 10, setName = "rogue_2"),
            Item("rog_boots_2", context.getString(R.string.item_rog_boots_2), context.getString(R.string.item_rog_boots_2_desc), ItemType.BOOTS, 400, agiBonus = 8, vitBonus = 4, requiredClass = "rogue", minLevel = 10, setName = "rogue_2"),
            Item("rog_daggers_2", context.getString(R.string.item_rog_daggers_2), context.getString(R.string.item_rog_daggers_2_desc), ItemType.WEAPON, 800, strBonus = 10, agiBonus = 12, requiredClass = "rogue", minLevel = 10),
        )
    }

    fun getItemById(context: Context, id: String): Item? {
        return getItems(context).find { it.id == id }
    }

    fun getItemIcon(item: Item): Int {
        val id = item.id
        return when (item.type) {
            ItemType.HEALING -> R.drawable.ic_item_healing
            ItemType.MANA -> R.drawable.ic_item_mana
            ItemType.POWER_UP -> R.drawable.ic_item_strength
            ItemType.OTHER -> R.drawable.ic_item_strength
            ItemType.WEAPON -> {
                if (id.contains("sword")) R.drawable.ic_item_sword
                else if (id.contains("staff")) R.drawable.ic_item_staff
                else R.drawable.ic_item_dagger
            }
            ItemType.HELMET -> {
                if (id.contains("war_helmet")) R.drawable.ic_item_warrior_helmet
                else if (id.contains("mag_hat")) R.drawable.ic_item_mage_hat
                else if (id.contains("rog_hood")) R.drawable.ic_item_rogue_hood
                else R.drawable.ic_item_warrior_helmet
            }
            ItemType.CHESTPLATE -> {
                if (id.contains("war_chest")) R.drawable.ic_item_warrior_chest
                else if (id.contains("mag_robe")) R.drawable.ic_item_mage_robe
                else if (id.contains("rog_tunic")) R.drawable.ic_item_rogue_tunic
                else R.drawable.ic_item_warrior_chest
            }
            ItemType.PANTS -> {
                if (id.contains("war_pants")) R.drawable.ic_item_warrior_pants
                else if (id.contains("mag_pants")) R.drawable.ic_item_mage_pants
                else if (id.contains("rog_leggings")) R.drawable.ic_item_rogue_pants
                else R.drawable.ic_item_warrior_pants
            }
            ItemType.BOOTS -> {
                if (id.contains("war_boots")) R.drawable.ic_item_warrior_boots
                else if (id.contains("mag_sandals")) R.drawable.ic_item_mage_boots
                else if (id.contains("rog_boots")) R.drawable.ic_item_rogue_boots
                else R.drawable.ic_item_warrior_boots
            }
        }
    }
}
