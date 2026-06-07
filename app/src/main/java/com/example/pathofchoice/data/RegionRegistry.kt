package com.example.pathofchoice.data

import android.content.Context
import com.example.pathofchoice.R
import com.example.pathofchoice.models.Enemy
import com.example.pathofchoice.models.Region

object RegionRegistry {
    fun getRegions(context: Context): List<Region> {
        return listOf(
            Region(
                "woods",
                context.getString(R.string.region_woods_name),
                context.getString(R.string.region_woods_desc),
                1,
                listOf(
                    Enemy(
                        context.getString(R.string.enemy_forest_wolf),
                        60, 60, 10,
                        R.drawable.enemy_forest_wolf,
                        R.drawable.bg_whispering_woods,
                        context.getString(R.string.skill_quick_bite),
                        12,
                        context.getString(R.string.skill_howl_attack),
                        15,
                        8, 35, 75
                    ),
                    Enemy(
                        context.getString(R.string.enemy_angry_bee),
                        30, 30, 5,
                        R.drawable.enemy_angry_bee,
                        R.drawable.bg_whispering_woods,
                        context.getString(R.string.skill_sting),
                        8,
                        context.getString(R.string.skill_buzz),
                        4,
                        0, 15, 30
                    )
                )
            ),
            Region(
                "caves",
                context.getString(R.string.region_caves_name),
                context.getString(R.string.region_caves_desc),
                10,
                listOf(
                    Enemy(
                        context.getString(R.string.enemy_shadow_bat),
                        80, 80, 15,
                        R.drawable.enemy_shadow_bat,
                        R.drawable.bg_crystal_caves,
                        context.getString(R.string.skill_life_drain),
                        18,
                        context.getString(R.string.skill_sonic_screech),
                        20,
                        10, 50, 120
                    ),
                    Enemy(
                        context.getString(R.string.enemy_stone_golem),
                        150, 150, 25,
                        R.drawable.enemy_stone_golem,
                        R.drawable.bg_crystal_caves,
                        context.getString(R.string.skill_earthquake),
                        35,
                        context.getString(R.string.skill_rock_throw),
                        28,
                        15, 100, 250
                    )
                )
            ),
            Region(
                "desert",
                context.getString(R.string.region_desert_name),
                context.getString(R.string.region_desert_desc),
                5,
                listOf(
                    Enemy(
                        context.getString(R.string.enemy_sand_serpent),
                        200, 200, 35,
                        R.drawable.enemy_sand_serpent,
                        R.drawable.bg_scorched_sands,
                        context.getString(R.string.skill_venom_spit),
                        45,
                        context.getString(R.string.skill_sand_wrap),
                        40,
                        20, 150, 400
                    ),
                    Enemy(
                        context.getString(R.string.enemy_cactus_thug),
                        180, 180, 30,
                        R.drawable.enemy_cactus_thug,
                        R.drawable.bg_scorched_sands,
                        context.getString(R.string.skill_needle_storm),
                        38,
                        context.getString(R.string.skill_prickly_punch),
                        32,
                        25, 130, 350
                    )
                )
            ),
            Region(
                "citadel",
                context.getString(R.string.region_citadel_name),
                context.getString(R.string.region_citadel_desc),
                20,
                listOf(
                    Enemy(
                        context.getString(R.string.enemy_abyssal_knight),
                        400, 400, 60,
                        R.drawable.enemy_abyssal_knight,
                        R.drawable.bg_dark_citadel,
                        context.getString(R.string.skill_chaos_blade),
                        80,
                        context.getString(R.string.skill_soul_crush),
                        70,
                        50, 500, 1000
                    ),
                    Enemy(
                        context.getString(R.string.enemy_wraith),
                        300, 300, 50,
                        R.drawable.enemy_wraith,
                        R.drawable.bg_dark_citadel,
                        context.getString(R.string.skill_ghostly_wail),
                        65,
                        context.getString(R.string.skill_ethereal_grasp),
                        60,
                        40, 400, 800
                    )
                )
            )
        )
    }

    fun getRegionById(context: Context, id: String): Region? {
        return getRegions(context).find { it.id == id }
    }
}
