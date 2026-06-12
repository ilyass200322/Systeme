package com.example.quizapp

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator

class SoundManager(private val context: Context) {
    private var soundPool: SoundPool? = null
    private var correctSoundId: Int = 0
    private var incorrectSoundId: Int = 0
    private var clickSoundId: Int = 0
    
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        // Try to load sounds if they exist in res/raw (user would need to add them)
        correctSoundId = loadSound("correct")
        incorrectSoundId = loadSound("incorrect")
        clickSoundId = loadSound("click")
    }

    private fun loadSound(name: String): Int {
        val id = context.resources.getIdentifier(name, "raw", context.packageName)
        return if (id != 0) soundPool?.load(context, id, 1) ?: 0 else 0
    }

    fun playCorrect() {
        if (correctSoundId != 0) {
            soundPool?.play(correctSoundId, 1f, 1f, 1, 0, 1f)
        } else {
            // Fallback to a system tone if no file provided
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 200)
        }
    }

    fun playIncorrect() {
        if (incorrectSoundId != 0) {
            soundPool?.play(incorrectSoundId, 1f, 1f, 1, 0, 1f)
        } else {
            // Fallback to a system tone
            toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 300)
        }
    }

    fun playClick() {
        if (clickSoundId != 0) {
            soundPool?.play(clickSoundId, 1f, 1f, 1, 0, 1f)
        }
    }
    
    fun release() {
        soundPool?.release()
        soundPool = null
        toneGenerator.release()
    }
}
