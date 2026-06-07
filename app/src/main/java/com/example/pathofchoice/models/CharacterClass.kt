package com.example.pathofchoice.models

data class CharacterClass(
    val id: String,
    val name: String,
    val description: String,
    val startStrength: Int,
    val startMagic: Int,
    val startVitality: Int,
    val startAgility: Int,
    val skillIds: List<String>
)
