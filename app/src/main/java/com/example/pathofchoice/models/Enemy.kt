package com.example.pathofchoice.models

data class Enemy(
    val name: String,
    val maxHp: Int,
    var currentHp: Int,
    val attackDamage: Int,
    val imageResId: Int,
    val backgroundResId: Int,
    val skill1Name: String,
    val skill1Damage: Int,
    val skill2Name: String,
    val skill2Damage: Int,
    val healAmount: Int,
    val goldReward: Int,
    val xpReward: Int,
    val isElite: Boolean = false
)
