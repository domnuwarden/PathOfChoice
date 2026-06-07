package com.example.pathofchoice.models

data class Region(
    val id: String,
    val name: String,
    val description: String,
    val minLevel: Int,
    val possibleEnemies: List<Enemy>
)
