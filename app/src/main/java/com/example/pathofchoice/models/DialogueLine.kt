package com.example.pathofchoice.models

data class DialogueLine(
    val speakerName: String,
    val text: String,
    val avatarResId: Int? = null,
    val isLeftSide: Boolean = true
)
