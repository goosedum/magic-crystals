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
 *
 * Music mapping (from assets/music/):
 *   - Menu:  "Florist.mp3"            — chill ambient for main menu
 *   - Game:  Random from game tracks   — energetic gameplay music
 *   - Shop:  "Buy Something! (Radio Edit).mp3" — upbeat shop vibes
 *   - Win:   "Cat caffe.mp3"           — cheerful level-complete
 *
 * Sound effects mapping (from assets/sounds/):
 *   - Match/cascade: explosion.wav
 *   - Swap:          random swoosh (swosh-01..43.flac)
 *   - Invalid move:  hit01.wav
 *   - Booster:       explosion.wav (louder)
 *   - Level complete / Game over: handled via music transition
 */
@Singleton
class SoundManager @Inject constructor(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<String, Int>()
    private val swooshIds = mutableListOf<Int>()

    var soundEnabled: Boolean = true
    var musicEnabled: Boolean = true
    private var currentMusicKey: String? = null
    private var musicVolume: Float = 0.5f

    // Available game tracks to randomize during gameplay
    private val gameMusicTracks = listOf(
        "music/Countryside.mp3",
        "music/Cue.mp3",
        "music/Morning rain.mp3",
        "music/Oceanside.mp3",
        "music/Rainy Forest.mp3",
        "music/Bartender.mp3",
        "music/song18.mp3",
        "music/A cup of tea.mp3"
    )

    // Music keys → asset paths
    private val musicPaths = mapOf(
        "music_menu" to "music/Florist.mp3",
        "music_shop" to "music/menu_theme/Buy Something! (Radio Edit).mp3",
        "music_win"  to "music/Cat caffe.mp3",
        "music_snow" to "music/Snowfall (Looped ver.).ogg"
    )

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

        // Load core sound effects
        loadSound("sound_match", "sounds/explosion.wav")
        loadSound("sound_cascade", "sounds/explosion.wav")
        loadSound("sound_booster", "sounds/explosion.wav")
        loadSound("sound_invalid_move", "sounds/hit01.wav")
        loadSound("sound_level_complete", "sounds/hit01.wav")
        loadSound("sound_game_over", "sounds/hit01.wav")

        // Load swoosh sounds for swipe/swap
        for (i in 1..43) {
            val fileName = "sounds/swoshes/swosh-%02d.flac".format(i)
            try {
                val afd = context.assets.openFd(fileName)
                val id = soundPool?.load(afd, 1) ?: -1
                if (id != -1) swooshIds.add(id)
                afd.close()
            } catch (e: Exception) {
                Log.d("SoundManager", "Swoosh not found: $fileName")
            }
        }
    }

    private fun loadSound(key: String, assetPath: String) {
        try {
            val afd = context.assets.openFd(assetPath)
            val soundId = soundPool?.load(afd, 1) ?: -1
            if (soundId != -1) soundMap[key] = soundId
            afd.close()
        } catch (e: Exception) {
            Log.d("SoundManager", "Sound not loaded: $key ($assetPath)")
        }
    }

    /**
     * Play a short sound effect.
     */
    fun play(soundName: String, volume: Float = 1.0f) {
        if (!soundEnabled) return

        // For swap sounds, pick a random swoosh
        if (soundName == "sound_swap" || soundName == "sound_shuffle") {
            if (swooshIds.isNotEmpty()) {
                val id = swooshIds.random()
                soundPool?.play(id, volume, volume, 1, 0, 1.0f)
            }
            return
        }

        val soundId = soundMap[soundName] ?: return
        soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    /**
     * Play background music by a key name.
     * Supports: "music_menu", "music_game", "music_shop", "music_win", "music_snow"
     */
    fun playMusic(musicKey: String) {
        if (!musicEnabled) return
        if (currentMusicKey == musicKey && mediaPlayer?.isPlaying == true) return

        stopMusic()
        currentMusicKey = musicKey

        // Resolve the actual asset path
        val assetPath = if (musicKey == "music_game") {
            gameMusicTracks.random()
        } else {
            musicPaths[musicKey] ?: return
        }

        try {
            val afd = context.assets.openFd(assetPath)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                isLooping = true
                setVolume(musicVolume, musicVolume)
                setOnPreparedListener { start() }
                prepareAsync()
            }
            afd.close()
            Log.d("SoundManager", "Playing music: $assetPath")
        } catch (e: Exception) {
            Log.e("SoundManager", "Music error [$assetPath]: ${e.message}")
        }
    }

    fun pauseMusic() {
        try {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        } catch (_: Exception) {}
    }

    fun resumeMusic() {
        if (!musicEnabled) return
        try {
            mediaPlayer?.start()
        } catch (_: Exception) {}
    }

    fun stopMusic() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            currentMusicKey = null
        } catch (_: Exception) {
            mediaPlayer = null
            currentMusicKey = null
        }
    }

    fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(musicVolume, musicVolume)
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
