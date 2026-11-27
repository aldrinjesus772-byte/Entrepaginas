package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure native Android 16-bit synthesizer reproducing the gentle music-box melodies
 * and tactile SFX of Entre Páginas with zero external audio assets or permissions.
 */
class SoundEngine {

    private data class ZoneMusic(
        val tempoMs: Long,
        val notes: DoubleArray,
        val bass: DoubleArray,
        val triangleWave: Boolean,
        val hasRain: Boolean = false
    )

    private val themes: Map<String, ZoneMusic> = mapOf(
        ZoneId.CASA.key to ZoneMusic(
            tempoMs = 780L,
            notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 698.46, 880.0, 659.25, 587.33),
            bass = doubleArrayOf(130.81, 130.81, 174.61, 174.61, 220.0, 220.0, 196.0, 196.0),
            triangleWave = true
        ),
        ZoneId.FOTOGRAFIAS.key to ZoneMusic(
            tempoMs = 650L,
            notes = doubleArrayOf(587.33, 739.99, 880.0, 1108.73, 987.77, 739.99, 659.25, 880.0),
            bass = doubleArrayOf(146.83, 146.83, 185.0, 185.0, 164.81, 164.81, 146.83, 146.83),
            triangleWave = false
        ),
        ZoneId.DIFICILES.key to ZoneMusic(
            tempoMs = 960L,
            notes = doubleArrayOf(440.0, 523.25, 659.25, 493.88, 392.0, 493.88, 523.25, 440.0),
            bass = doubleArrayOf(110.0, 110.0, 87.31, 87.31, 98.0, 98.0, 110.0, 110.0),
            triangleWave = false,
            hasRain = true
        ),
        ZoneId.FELICES.key to ZoneMusic(
            tempoMs = 560L,
            notes = doubleArrayOf(587.33, 783.99, 987.77, 1174.66, 880.0, 987.77, 783.99, 659.25),
            bass = doubleArrayOf(196.0, 196.0, 164.81, 164.81, 130.81, 130.81, 146.83, 146.83),
            triangleWave = true
        ),
        ZoneId.ULTIMO.key to ZoneMusic(
            tempoMs = 520L,
            notes = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 783.99, 659.25, 587.33),
            bass = doubleArrayOf(174.61, 174.61, 196.0, 196.0, 220.0, 220.0, 196.0, 196.0),
            triangleWave = true
        ),
        "ending" to ZoneMusic(
            tempoMs = 880L,
            notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5, 987.77, 783.99, 659.25, 523.25),
            bass = doubleArrayOf(130.81, 130.81, 174.61, 174.61, 196.0, 196.0, 130.81, 130.81),
            triangleWave = false
        )
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    @Volatile private var muted: Boolean = false
    @Volatile private var pausedByLifecycle: Boolean = false
    @Volatile private var currentThemeKey: String? = null

    fun isMuted(): Boolean = muted

    fun toggleMute(): Boolean {
        muted = !muted
        return muted
    }

    fun onLifecyclePause() {
        pausedByLifecycle = true
    }

    fun onLifecycleResume() {
        pausedByLifecycle = false
    }

    fun playZoneTheme(zoneId: ZoneId) = playThemeKey(zoneId.key)

    fun playEndingTheme() = playThemeKey("ending")

    private fun playThemeKey(key: String) {
        if (currentThemeKey == key && musicJob?.isActive == true) return
        stopTheme()
        currentThemeKey = key
        val music = themes[key] ?: return
        musicJob = scope.launch {
            var step = 0
            while (isActive && currentThemeKey == key) {
                if (!muted && !pausedByLifecycle) {
                    val noteFreq = music.notes[step % music.notes.size]
                    val bassFreq = music.bass[step % music.bass.size]
                    val durationSec = (music.tempoMs / 1000.0).coerceAtMost(0.95)
                    val pcm = synthesizeMusicStep(
                        noteFreq = noteFreq,
                        bassFreq = bassFreq,
                        durationSec = durationSec,
                        triangle = music.triangleWave,
                        rain = music.hasRain
                    )
                    playPcm(pcm)
                }
                step = (step + 1) % music.notes.size
                delay(music.tempoMs)
            }
        }
    }

    fun stopTheme() {
        currentThemeKey = null
        musicJob?.cancel()
        musicJob = null
    }

    fun release() {
        stopTheme()
    }

    fun playJump() = playSfxAsync {
        synthesizeSweep(260.0, 520.0, 0.14, 0.14, triangle = true)
    }

    fun playLand() = playSfxAsync {
        synthesizeSweep(120.0, 58.0, 0.08, 0.12, triangle = false)
    }

    fun playMeow() = playSfxAsync {
        val base = 710.0 + Random.nextDouble() * 80.0
        val count = (SAMPLE_RATE * 0.28).toInt()
        val buf = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = if (t < 0.09) {
                base * (0.85 + (0.41 * (t / 0.09)))
            } else {
                base * (1.26 - 0.34 * ((t - 0.09) / 0.19))
            }
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = if (t < 0.04) t / 0.04 else exp(-(t - 0.04) * 10.0)
            val tri = (2.0 / PI) * kotlin.math.asin(sin(phase))
            buf[i] = (tri * env * 0.20 * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        buf
    }

    fun playCollectPhoto() = playSfxAsync {
        synthesizeArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.075, 0.36, 0.16, false)
    }

    fun playFragment() = playSfxAsync {
        synthesizeArpeggio(doubleArrayOf(587.33, 880.0), 0.07, 0.24, 0.14, true)
    }

    fun playReconstruct() = playSfxAsync {
        synthesizeArpeggio(doubleArrayOf(440.0, 554.37, 659.25, 880.0, 1108.73), 0.085, 0.45, 0.15, false)
    }

    fun playAlbumOpen() = playSfxAsync {
        val count = (SAMPLE_RATE * 0.12).toInt()
        val buf = ShortArray(count)
        var prev = 0.0
        for (i in 0 until count) {
            val env = (1.0 - i.toDouble() / count) * 0.16
            val n = Random.nextDouble() * 2.0 - 1.0
            val hp = n - prev * 0.65
            prev = n
            buf[i] = (hp * env * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        buf
    }

    fun playPortal() = playSfxAsync {
        synthesizeArpeggio(doubleArrayOf(329.63, 440.0, 587.33, 880.0), 0.06, 0.55, 0.12, false)
    }

    fun playInteract() = playSfxAsync {
        synthesizeSweep(493.88, 659.25, 0.12, 0.11, triangle = false)
    }

    fun playSecret() = playSfxAsync {
        synthesizeArpeggio(doubleArrayOf(659.25, 783.99, 987.77, 1318.5), 0.065, 0.30, 0.13, true)
    }

    fun playPush() = playSfxAsync {
        synthesizeSweep(95.0, 70.0, 0.09, 0.07, triangle = true)
    }

    fun playDoorKey() = playSfxAsync {
        synthesizeArpeggio(doubleArrayOf(2200.0, 2650.0, 1980.0, 220.0), 0.12, 0.16, 0.10, false)
    }

    private fun playSfxAsync(generator: () -> ShortArray) {
        if (muted || pausedByLifecycle) return
        scope.launch {
            playPcm(generator())
        }
    }

    private fun synthesizeMusicStep(
        noteFreq: Double,
        bassFreq: Double,
        durationSec: Double,
        triangle: Boolean,
        rain: Boolean
    ): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val buf = ShortArray(count)
        var rainState = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = if (t < 0.025) t / 0.025 else exp(-(t - 0.025) * 4.2)
            val bassEnv = if (t < 0.04) t / 0.04 else exp(-(t - 0.04) * 3.0)
            val leadRaw = sin(2.0 * PI * noteFreq * t)
            val lead = if (triangle) (2.0 / PI) * kotlin.math.asin(leadRaw) else leadRaw
            val bass = sin(2.0 * PI * bassFreq * t)
            var sample = lead * env * 0.095 + bass * bassEnv * 0.065
            if (rain) {
                val white = Random.nextDouble() * 2.0 - 1.0
                rainState = rainState * 0.88 + white * 0.12
                sample += rainState * 0.038
            }
            buf[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return buf
    }

    private fun synthesizeSweep(
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        gain: Double,
        triangle: Boolean
    ): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val buf = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (1.0 - progress) * gain
            val wave = if (triangle) {
                2.0 * abs(2.0 * ((phase / (2.0 * PI)) % 1.0) - 1.0) - 1.0
            } else {
                sin(phase)
            }
            buf[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return buf
    }

    private fun synthesizeArpeggio(
        freqs: DoubleArray,
        stepSec: Double,
        noteDecaySec: Double,
        gain: Double,
        triangle: Boolean
    ): ShortArray {
        val totalSec = freqs.size * stepSec + noteDecaySec
        val count = (SAMPLE_RATE * totalSec).toInt().coerceAtLeast(1)
        val buf = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            for (idx in freqs.indices) {
                val localT = t - idx * stepSec
                if (localT >= 0.0 && localT < noteDecaySec) {
                    val env = if (localT < 0.015) localT / 0.015 else exp(-(localT - 0.015) * (5.5 / noteDecaySec))
                    val s = sin(2.0 * PI * freqs[idx] * localT)
                    val w = if (triangle) (2.0 / PI) * kotlin.math.asin(s) else s
                    acc += w * env * gain
                }
            }
            buf[i] = (acc * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return buf
    }

    private fun playPcm(pcm: ShortArray) {
        if (muted || pausedByLifecycle || pcm.isEmpty()) return
        runCatching {
            val byteSize = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(byteSize)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size.toDouble() / SAMPLE_RATE) * 1000.0).toLong() + 35L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
