package com.example.pathofchoice.util

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.example.pathofchoice.R
import com.example.pathofchoice.models.DialogueLine

class DialogueManager(
    private val dialogueView: View,
    private val onFinished: () -> Unit
) {
    private val tvName: TextView = dialogueView.findViewById(R.id.tvDialogueSpeakerName)
    private val tvText: TextView = dialogueView.findViewById(R.id.tvDialogueText)
    private val ivAvatar: ImageView = dialogueView.findViewById(R.id.ivDialogueAvatar)
    private val ivNextIndicator: ImageView = dialogueView.findViewById(R.id.ivNextIndicator)

    private val dialogueQueue = mutableListOf<DialogueLine>()
    private var currentLineIndex = 0
    private var isTyping = false
    private var fullText = ""
    private val handler = Handler(Looper.getMainLooper())
    private var charIndex = 0
    private val typingSpeedMs = 25L

    private val blinkingAnimator by lazy {
        ObjectAnimator.ofFloat(ivNextIndicator, "alpha", 1.0f, 0.2f).apply {
            duration = 600
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
        }
    }

    init {

        dialogueView.findViewById<View>(R.id.cvDialogueBox).setOnClickListener {
            handleInteraction()
        }

        dialogueView.setOnClickListener {
            handleInteraction()
        }
        ivNextIndicator.visibility = View.INVISIBLE
    }

    fun startDialogue(lines: List<DialogueLine>) {
        dialogueQueue.clear()
        dialogueQueue.addAll(lines)
        currentLineIndex = 0
        dialogueView.visibility = View.VISIBLE
        displayCurrentLine()
    }

    private fun displayCurrentLine() {
        if (currentLineIndex >= dialogueQueue.size) {
            finishDialogue()
            return
        }

        val currentLine = dialogueQueue[currentLineIndex]
        tvName.text = currentLine.speakerName

        if (currentLine.avatarResId != null) {
            ivAvatar.setImageResource(currentLine.avatarResId)
            ivAvatar.visibility = View.VISIBLE
        } else {
            ivAvatar.visibility = View.GONE
        }

        fullText = currentLine.text
        tvText.text = ""
        charIndex = 0
        isTyping = true
        ivNextIndicator.visibility = View.INVISIBLE
        blinkingAnimator.cancel()

        handler.post(typewriterRunnable)
    }

    private val typewriterRunnable = object : Runnable {
        override fun run() {
            if (charIndex <= fullText.length) {
                tvText.text = fullText.substring(0, charIndex)
                charIndex++
                handler.postDelayed(this, typingSpeedMs)
            } else {
                finishTyping()
            }
        }
    }

    private fun finishTyping() {
        handler.removeCallbacks(typewriterRunnable)
        tvText.text = fullText
        isTyping = false
        ivNextIndicator.visibility = View.VISIBLE
        blinkingAnimator.start()
    }

    private fun handleInteraction() {
        if (isTyping) {
            finishTyping()
        } else {
            currentLineIndex++
            displayCurrentLine()
        }
    }

    private fun finishDialogue() {
        blinkingAnimator.cancel()
        dialogueView.visibility = View.GONE
        onFinished()
    }
}
