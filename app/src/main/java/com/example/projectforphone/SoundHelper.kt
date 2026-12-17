package com.example.projectforphone

import android.media.AudioManager
import android.media.ToneGenerator

object SoundHelper {
    private var toneGen: ToneGenerator? = null

    fun playClick(enabled: Boolean) {
        if (!enabled) return
        try {
            if (toneGen == null) {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            }
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playSuccess(enabled: Boolean) {
        if (!enabled) return
        try {
            if (toneGen == null) {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            }
            toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
