package com.example.pathofchoice.data

import android.content.Context
import com.example.pathofchoice.R
import com.example.pathofchoice.models.CharacterClass
import com.example.pathofchoice.models.EffectType
import com.example.pathofchoice.models.Skill
import com.example.pathofchoice.models.StatType

object ClassRegistry {

    fun getSkills(context: Context): List<Skill> {
        return listOf(

            Skill("warrior_strike", context.getString(R.string.skill_power_strike), context.getString(R.string.skill_power_strike_desc), 10, 1.5, StatType.STRENGTH, EffectType.DAMAGE),
            Skill("shield_bash", context.getString(R.string.skill_shield_bash), context.getString(R.string.skill_shield_bash_desc), 15, 1.2, StatType.STRENGTH, EffectType.DAMAGE, 2),

            Skill("fireball", context.getString(R.string.skill_fireball), context.getString(R.string.skill_fireball_desc), 20, 2.0, StatType.MAGIC, EffectType.DAMAGE),
            Skill("heal_light", context.getString(R.string.skill_lesser_heal), context.getString(R.string.skill_lesser_heal_desc), 40, 1.2, StatType.MAGIC, EffectType.HEALING, 6),

            Skill("backstab", context.getString(R.string.skill_backstab), context.getString(R.string.skill_backstab_desc), 12, 1.8, StatType.STRENGTH, EffectType.DAMAGE, 1),
            Skill("quick_shot", context.getString(R.string.skill_quick_shot), context.getString(R.string.skill_quick_shot_desc), 10, 1.3, StatType.STRENGTH, EffectType.DAMAGE)
        )
    }

    fun getSkillById(context: Context, id: String): Skill? {
        return getSkills(context).find { it.id == id }
    }

    fun getClasses(context: Context): List<CharacterClass> {
        return listOf(
            CharacterClass(
                "warrior", context.getString(R.string.warrior), context.getString(R.string.class_desc_warrior),
                15, 5, 15, 8, listOf("warrior_strike", "shield_bash")
            ),
            CharacterClass(
                "mage", context.getString(R.string.mage), context.getString(R.string.class_desc_mage),
                5, 20, 8, 10, listOf("fireball", "heal_light")
            ),
            CharacterClass(
                "rogue", context.getString(R.string.rogue), context.getString(R.string.class_desc_rogue),
                10, 8, 10, 18, listOf("backstab", "quick_shot")
            )
        )
    }

    fun getClassById(context: Context, id: String): CharacterClass? {
        return getClasses(context).find { it.id == id }
    }
}
