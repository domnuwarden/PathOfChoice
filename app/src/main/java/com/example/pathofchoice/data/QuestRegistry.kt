package com.example.pathofchoice.data

import android.content.Context
import com.example.pathofchoice.R
import com.example.pathofchoice.models.Quest

object QuestRegistry {
    fun getQuests(context: Context): List<Quest> {

        val woodsEnemies = listOf(
            context.getString(R.string.enemy_forest_wolf),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_forest_wolf)),
            context.getString(R.string.enemy_angry_bee),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_angry_bee))
        )

        val desertEnemies = listOf(
            context.getString(R.string.enemy_sand_serpent),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_sand_serpent)),
            context.getString(R.string.enemy_cactus_thug),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_cactus_thug))
        )

        val cavesEnemies = listOf(
            context.getString(R.string.enemy_shadow_bat),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_shadow_bat)),
            context.getString(R.string.enemy_stone_golem),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_stone_golem))
        )

        val citadelEnemies = listOf(
            context.getString(R.string.enemy_abyssal_knight),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_abyssal_knight)),
            context.getString(R.string.enemy_wraith),
            context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_wraith))
        )

        return listOf(
            Quest(
                id = "quest_tutorial",
                title = context.getString(R.string.quest_title_tutorial),
                description = context.getString(R.string.quest_desc_tutorial),
                targetObjective = context.getString(R.string.quest_obj_tutorial),
                requiredLevel = 1,
                rewardGold = 20,
                rewardXp = 50,
                targetEnemies = listOf(context.getString(R.string.enemy_training_dummy))
            ),
            Quest(
                id = "quest_woods_slay_all",
                title = context.getString(R.string.quest_title_woods),
                description = context.getString(R.string.quest_desc_woods),
                targetObjective = context.getString(R.string.quest_obj_woods),
                requiredLevel = 1,
                rewardGold = 80,
                rewardXp = 150,
                prereqQuestId = "quest_tutorial",
                targetEnemies = woodsEnemies
            ),
            Quest(
                id = "quest_desert_slay_all",
                title = context.getString(R.string.quest_title_desert),
                description = context.getString(R.string.quest_desc_desert),
                targetObjective = context.getString(R.string.quest_obj_desert),
                requiredLevel = 5,
                rewardGold = 200,
                rewardXp = 400,
                prereqQuestId = "quest_woods_slay_all",
                targetEnemies = desertEnemies
            ),
            Quest(
                id = "quest_cave_slay_all",
                title = context.getString(R.string.quest_title_cave),
                description = context.getString(R.string.quest_desc_cave),
                targetObjective = context.getString(R.string.quest_obj_cave),
                requiredLevel = 10,
                rewardGold = 450,
                rewardXp = 800,
                prereqQuestId = "quest_desert_slay_all",
                targetEnemies = cavesEnemies
            ),
            Quest(
                id = "quest_citadel_slay_all",
                title = context.getString(R.string.quest_title_citadel),
                description = context.getString(R.string.quest_desc_citadel),
                targetObjective = context.getString(R.string.quest_obj_citadel),
                requiredLevel = 20,
                rewardGold = 800,
                rewardXp = 1500,
                prereqQuestId = "quest_cave_slay_all",
                targetEnemies = citadelEnemies
            ),
            Quest(
                id = "quest_citadel_boss",
                title = context.getString(R.string.quest_title_boss),
                description = context.getString(R.string.quest_desc_boss),
                targetObjective = context.getString(R.string.quest_obj_boss),
                requiredLevel = 30,
                rewardGold = 2000,
                rewardXp = 4000,
                prereqQuestId = "quest_citadel_slay_all",
                targetEnemies = listOf(
                    context.getString(R.string.enemy_abyssal_overlord),
                    context.getString(R.string.combat_elite_prefix, context.getString(R.string.enemy_abyssal_overlord))
                )
            )
        )
    }

    fun getQuestById(context: Context, id: String): Quest? {
        return getQuests(context).find { it.id == id }
    }
}
