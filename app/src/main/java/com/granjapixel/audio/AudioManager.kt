package com.granjapixel.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Efectos de sonido cortos reproducidos con baja latencia mediante [SoundPool].
 */
enum class SfxType(val rawResName: String) {
    UI_CLICK("sfx_ui_click"),
    PLANT("sfx_plant"),
    HARVEST("sfx_harvest"),
    COINS("sfx_coins"),
    SOL("sfx_sol"),
    MUTATION("sfx_mutation"),
    EGG_HATCH("sfx_egg_hatch"),
    GIFT_OPEN("sfx_gift_open"),
    STEP("sfx_step")
}

/**
 * Pistas musicales de fondo reproducidas en bucle suave mediante [MediaPlayer].
 */
enum class BgmTrack(val rawResName: String) {
    RANCHO("bgm_rancho"),
    NAVIDAD("bgm_navidad")
}

/**
 * Preferencias de audio persistidas localmente en SharedPreferences.
 */
data class AudioSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true
)

/**
 * Motor de audio centralizado para Rancho Solar (Fase 4):
 * - [SoundPool] con hasta 6 streams simultáneos de baja latencia para SFX.
 * - [MediaPlayer] en bucle suave con volumen moderado para `bgm_rancho` y `bgm_navidad`.
 * - Manejo seguro de ciclo de vida (`onPause` / `onResume` / `release`) y protección anti-crashes
 *   si falta algún archivo en `res/raw/`.
 */
class AudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(
        AudioSettings(
            musicEnabled = prefs.getBoolean(KEY_MUSIC_ENABLED, true),
            sfxEnabled = prefs.getBoolean(KEY_SFX_ENABLED, true)
        )
    )
    val settings: StateFlow<AudioSettings> = _settings.asStateFlow()

    private val soundPool: SoundPool
    private val sfxSoundIds = mutableMapOf<SfxType, Int>()
    private val loadedSoundIds = mutableSetOf<Int>()

    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: BgmTrack? = null
    private var desiredTrack: BgmTrack = BgmTrack.RANCHO
    private var isAppInForeground: Boolean = true
    private var isReleased: Boolean = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(MAX_SFX_STREAMS)
            .setAudioAttributes(attrs)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                synchronized(loadedSoundIds) {
                    loadedSoundIds.add(sampleId)
                }
            }
        }

        preloadSfx()
    }

    private fun preloadSfx() {
        SfxType.entries.forEach { sfx ->
            val resId = resolveRawResId(sfx.rawResName)
            if (resId != 0) {
                runCatching {
                    val soundId = soundPool.load(appContext, resId, 1)
                    if (soundId != 0) {
                        sfxSoundIds[sfx] = soundId
                    }
                }
            }
        }
    }

    /**
     * Reproduce un efecto corto si SFX está habilitado y el recurso existe en `res/raw/`.
     */
    fun playSfx(sfx: SfxType, volume: Float = DEFAULT_SFX_VOLUME) {
        if (isReleased || !_settings.value.sfxEnabled) return
        val soundId = sfxSoundIds[sfx] ?: return
        val ready = synchronized(loadedSoundIds) { soundId in loadedSoundIds }
        if (!ready) return
        val v = volume.coerceIn(0f, 1f)
        runCatching {
            soundPool.play(soundId, v, v, 1, 0, 1.0f)
        }
    }

    /**
     * Selecciona y reproduce la pista de música de fondo (`bgm_rancho` o `bgm_navidad`).
     * Si `bgm_navidad` no existiera en `res/raw/`, mantiene suavemente `bgm_rancho`.
     */
    fun playBgm(track: BgmTrack) {
        if (isReleased) return
        desiredTrack = track

        val effectiveTrack = if (resolveRawResId(track.rawResName) != 0) {
            track
        } else if (track == BgmTrack.NAVIDAD && resolveRawResId(BgmTrack.RANCHO.rawResName) != 0) {
            BgmTrack.RANCHO
        } else {
            return
        }

        if (!_settings.value.musicEnabled || !isAppInForeground) {
            if (currentTrack != effectiveTrack) {
                stopAndReleaseMediaPlayer()
                currentTrack = null
            }
            return
        }

        if (currentTrack == effectiveTrack && mediaPlayer != null) {
            runCatching {
                if (mediaPlayer?.isPlaying == false) {
                    mediaPlayer?.start()
                }
            }
            return
        }

        startTrack(effectiveTrack)
    }

    private fun startTrack(track: BgmTrack) {
        stopAndReleaseMediaPlayer()
        val resId = resolveRawResId(track.rawResName)
        if (resId == 0) return

        runCatching {
            val mp = MediaPlayer.create(appContext, resId) ?: return
            mp.isLooping = true
            mp.setVolume(DEFAULT_BGM_VOLUME, DEFAULT_BGM_VOLUME)
            mp.start()
            mediaPlayer = mp
            currentTrack = track
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        if (_settings.value.musicEnabled == enabled) return
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(musicEnabled = enabled)

        if (enabled) {
            if (isAppInForeground) {
                playBgm(desiredTrack)
            }
        } else {
            runCatching {
                if (mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
            }
        }
    }

    fun setSfxEnabled(enabled: Boolean) {
        if (_settings.value.sfxEnabled == enabled) return
        prefs.edit().putBoolean(KEY_SFX_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(sfxEnabled = enabled)
        if (enabled) {
            playSfx(SfxType.UI_CLICK)
        }
    }

    fun toggleMusic() = setMusicEnabled(!_settings.value.musicEnabled)

    fun toggleSfx() = setSfxEnabled(!_settings.value.sfxEnabled)

    /**
     * Pausa automáticamente la música al pasar la app a segundo plano (`onPause`).
     */
    fun onPause() {
        isAppInForeground = false
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    /**
     * Reanuda la música al volver a primer plano (`onResume`) si no está silenciada.
     */
    fun onResume() {
        isAppInForeground = true
        if (!_settings.value.musicEnabled || isReleased) return
        if (mediaPlayer != null && currentTrack != null) {
            runCatching {
                if (mediaPlayer?.isPlaying == false) {
                    mediaPlayer?.start()
                }
            }
        } else {
            playBgm(desiredTrack)
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        stopAndReleaseMediaPlayer()
        runCatching { soundPool.release() }
    }

    private fun stopAndReleaseMediaPlayer() {
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
        currentTrack = null
    }

    private fun resolveRawResId(name: String): Int =
        appContext.resources.getIdentifier(name, "raw", appContext.packageName)

    companion object {
        private const val PREFS_NAME = "rancho_solar_audio_prefs"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_SFX_ENABLED = "sfx_enabled"
        private const val MAX_SFX_STREAMS = 6
        private const val DEFAULT_BGM_VOLUME = 0.36f
        private const val DEFAULT_SFX_VOLUME = 0.85f
    }
}
