package com.example.projectforphone

import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent

object MediaActionHelper {
    fun playNext(context: Context) {
        sendMediaButtonEvent(context, KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun playPrevious(context: Context) {
        sendMediaButtonEvent(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    private fun sendMediaButtonEvent(context: Context, keyCode: Int) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val eventDown = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        val eventUp = KeyEvent(KeyEvent.ACTION_UP, keyCode)
        audioManager.dispatchMediaKeyEvent(eventDown)
        audioManager.dispatchMediaKeyEvent(eventUp)
    }
}
