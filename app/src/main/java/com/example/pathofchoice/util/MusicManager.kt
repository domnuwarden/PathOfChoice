package com.example.pathofchoice.util

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper

object MusicManager {
    private var mediaPlayer: MediaPlayer? = null
    private var currentResourceId: Int = -1
    private val handler = Handler(Looper.getMainLooper())
    private var pauseRunnable: Runnable? = null

    fun play(context: Context, resourceId: Int) {
        if (resourceId == 0) return

        pauseRunnable?.let { handler.removeCallbacks(it) }
        pauseRunnable = null

        if (currentResourceId == resourceId && mediaPlayer?.isPlaying == true) {
            return
        }

        stopCurrent()

        try {
            mediaPlayer = MediaPlayer.create(context.applicationContext, resourceId).apply {
                isLooping = true
                start()
            }
            currentResourceId = resourceId
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun pause() {
        pauseRunnable?.let { handler.removeCallbacks(it) }

        pauseRunnable = Runnable {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
        handler.postDelayed(pauseRunnable!!, 300)
    }

    fun stop() {
        pauseRunnable?.let { handler.removeCallbacks(it) }
        pauseRunnable = null
        stopCurrent()
    }

    private fun stopCurrent() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                it.release()
            }
        }
        mediaPlayer = null
        currentResourceId = -1
    }
}
