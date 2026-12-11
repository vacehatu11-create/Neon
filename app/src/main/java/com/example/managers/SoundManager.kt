package com.example.managers

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var musicEnabled = true
    private var sfxEnabled = true
    private var hapticsEnabled = true

    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    private val scorePcm: ShortArray by lazy { generateScoreBlip() }
    private val coinPcm: ShortArray by lazy { generateCoinArpeggio() }
    private val grazePcm: ShortArray by lazy { generateGrazeZap() }
    private val crashPcm: ShortArray by lazy { generateCrashBoom() }
    private val purchasePcm: ShortArray by lazy { generatePurchaseChord() }
    private val musicLoopPcm: ShortArray by lazy { generateSynthwaveLoop() }

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun updatePreferences(music: Boolean, sfx: Boolean, haptics: Boolean) {
        val wasMusic = musicEnabled
        musicEnabled = music
        sfxEnabled = sfx
        hapticsEnabled = haptics
        if (!musicEnabled && wasMusic) {
            stopMusic()
        }
    }

    fun startMusicIfEnabled() {
        if (!musicEnabled) return
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            runCatching {
                val buffer = musicLoopPcm
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.setLoopPoints(0, buffer.size, -1)
                track.setVolume(0.28f)
                track.play()
                musicTrack = track

                while (isActive && musicEnabled) {
                    delay(250L)
                }
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        runCatching {
            musicTrack?.stop()
            musicTrack?.release()
        }
        musicTrack = null
    }

    fun playScoreTick() {
        if (!sfxEnabled) return
        playOneShot(scorePcm, 0.35f)
    }

    fun playCoinPickup() {
        if (sfxEnabled) playOneShot(coinPcm, 0.50f)
        vibrateLight(18L)
    }

    fun playNearMiss() {
        if (sfxEnabled) playOneShot(grazePcm, 0.48f)
        vibrateLight(26L)
    }

    fun playCrash() {
        if (sfxEnabled) playOneShot(crashPcm, 0.72f)
        vibrateCrash()
    }

    fun playPurchase() {
        if (sfxEnabled) playOneShot(purchasePcm, 0.52f)
        vibrateLight(30L)
    }

    private fun playOneShot(pcm: ShortArray, volume: Float) {
        scope.launch {
            runCatching {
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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.setVolume(volume)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun vibrateLight(ms: Long) {
        if (!hapticsEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, 120))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    private fun vibrateCrash() {
        if (!hapticsEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(180L)
            }
        }
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }

    private fun generateScoreBlip(): ShortArray {
        val count = (sampleRate * 0.09f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val freq = 660f + (i.toFloat() / count) * 440f
            val env = exp(-t * 28f)
            (sin(2.0 * PI * freq * t) * env * 18000).toInt().toShort()
        }
    }

    private fun generateCoinArpeggio(): ShortArray {
        val count = (sampleRate * 0.19f).toInt()
        val half = count / 2
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val freq = if (i < half) 987.77f else 1318.51f
            val localT = if (i < half) t else (i - half).toFloat() / sampleRate
            val env = exp(-localT * 18f)
            (sin(2.0 * PI * freq * t) * env * 21000).toInt().toShort()
        }
    }

    private fun generateGrazeZap(): ShortArray {
        val count = (sampleRate * 0.14f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val freq = 1480f - (i.toFloat() / count) * 620f
            val env = exp(-t * 22f)
            val wave = sin(2.0 * PI * freq * t) + 0.35 * sin(4.0 * PI * freq * t)
            (wave * env * 14000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun generateCrashBoom(): ShortArray {
        val count = (sampleRate * 0.42f).toInt()
        val rnd = Random(42)
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val subFreq = 135f * exp(-t * 4.5f) + 38f
            val sub = sin(2.0 * PI * subFreq * t) * exp(-t * 6.5f)
            val noise = (rnd.nextFloat() * 2f - 1f) * exp(-t * 11f) * 0.7f
            ((sub * 0.75 + noise * 0.55) * 29000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun generatePurchaseChord(): ShortArray {
        val count = (sampleRate * 0.30f).toInt()
        val freqs = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 8f)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            ((sum / freqs.size) * env * 24000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun generateSynthwaveLoop(): ShortArray {
        val stepCount = 16
        val stepSeconds = 60f / 128f / 4f
        val totalSamples = (sampleRate * stepCount * stepSeconds).toInt()
        val bassNotes = floatArrayOf(
            55.0f, 55.0f, 110.0f, 55.0f,
            65.41f, 65.41f, 130.81f, 65.41f,
            73.42f, 73.42f, 146.83f, 73.42f,
            82.41f, 73.42f, 65.41f, 61.74f
        )
        val samplesPerStep = totalSamples / stepCount
        return ShortArray(totalSamples) { idx ->
            val step = (idx / samplesPerStep).coerceAtMost(stepCount - 1)
            val localSample = idx - step * samplesPerStep
            val localT = localSample.toFloat() / sampleRate
            val t = idx.toFloat() / sampleRate
            val freq = bassNotes[step]
            val env = exp(-localT * 11f)
            val bass = sin(2.0 * PI * freq * t) +
                0.45 * sin(4.0 * PI * freq * t) +
                0.22 * sin(6.0 * PI * freq * t)
            val arpFreq = if (step % 2 == 0) freq * 4f else freq * 3f
            val arpEnv = exp(-localT * 18f) * 0.25
            val arp = sin(2.0 * PI * arpFreq * t) * arpEnv
            val kick = if (step % 4 == 0) {
                val kf = 120f * exp(-localT * 24f) + 42f
                sin(2.0 * PI * kf * localT) * exp(-localT * 16f) * 0.65
            } else 0.0
            ((bass * env * 0.35 + arp + kick) * 14000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }
}
