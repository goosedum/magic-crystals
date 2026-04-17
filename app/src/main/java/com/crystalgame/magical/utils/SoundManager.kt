package com.crystalgame.magical.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages game sound effects (SoundPool) and background music (MediaPlayer).
 * Sound files are expected as empty placeholders until real assets are added.
 */
@Singleton
class SoundManager @Inject constructor(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<String, Int>()

    var soundEnabled: Boolean = true
    var musicEnabled: Boolean = true
    private var currentMusic: String? = null

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(audioAttributes)
            .build()

        // Try to load sounds from assets/sounds/
        val soundNames = listOf(
            "sound_match", "sound_booster", "sound_level_complete",
            "sound_game_over", "sound_button_click", "sound_swap",
            "sound_cascade", "sound_invalid_move"
        )

        soundNames.forEach { name ->
            try {
                val afd = context.assets.openFd("sounds/$name.ogg")
                val soundId = soundPool?.load(afd, 1) ?: -1
                if (soundId != -1) soundMap[name] = soundId
                afd.close()
            } catch (e: Exception) {
                // Sound file not found — skip silently
                Log.d("SoundManager", "Sound not available: $name")
            }
        }
    }

    /**
     * Play a short sound effect.
     */
    fun play(soundName: String, volume: Float = 1.0f) {
        if (!soundEnabled) return
        val soundId = soundMap[soundName] ?: return
        soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    /**
     * Play background music (looping).
     */
    fun playMusic(musicName: String) {
        if (!musicEnabled) return
        if (currentMusic == musicName && mediaPlayer?.isPlaying == true) return

        stopMusic()
        currentMusic = musicName

        try {
            val afd = context.assets.openFd("music/$musicName.ogg")
            mediaPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                isLooping = true
                setVolume(0.5f, 0.5f)
                prepare()
                start()
            }
            afd.close()
        } catch (e: Exception) {
            Log.d("SoundManager", "Music not available: $musicName")
        }
    }

    fun pauseMusic() {
        try {
            mediaPlayer?.pause()
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun resumeMusic() {
        if (!musicEnabled) return
        try {
            mediaPlayer?.start()
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun stopMusic() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            currentMusic = null
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun setMusicVolume(volume: Float) {
        mediaPlayer?.setVolume(volume, volume)
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
