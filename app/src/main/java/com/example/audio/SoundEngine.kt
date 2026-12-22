package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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

class SoundEngine(
    initialSoundEnabled: Boolean,
    initialAmbientEnabled: Boolean
) {
    @Volatile
    private var soundEnabled: Boolean = initialSoundEnabled

    @Volatile
    private var ambientEnabled: Boolean = initialAmbientEnabled

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var ambientJob: Job? = null

    private val sampleRate = 22050

    init {
        if (ambientEnabled) startAmbientLoop()
    }

    fun updateSettings(sound: Boolean, ambient: Boolean) {
        soundEnabled = sound
        if (ambient != ambientEnabled) {
            ambientEnabled = ambient
            if (ambient) startAmbientLoop() else stopAmbientLoop()
        }
    }

    fun playTap() {
        if (!soundEnabled) return
        playToneSequence(listOf(Tone(520.0, 40, 0.14)))
    }

    fun playHintReveal() {
        if (!soundEnabled) return
        playToneSequence(listOf(Tone(440.0, 65, 0.14), Tone(659.25, 95, 0.16)))
    }

    fun playCorrect() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                Tone(523.25, 90, 0.22),
                Tone(659.25, 90, 0.22),
                Tone(783.99, 160, 0.25)
            )
        )
    }

    fun playWrong() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                Tone(240.0, 120, 0.20),
                Tone(190.0, 160, 0.18)
            )
        )
    }

    fun playPoints() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                Tone(880.0, 75, 0.18),
                Tone(1174.66, 130, 0.20)
            )
        )
    }

    fun playRoundEnd() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                Tone(392.0, 90, 0.16),
                Tone(523.25, 140, 0.18)
            )
        )
    }

    fun playWin() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                Tone(523.25, 110, 0.22),
                Tone(659.25, 110, 0.22),
                Tone(783.99, 110, 0.22),
                Tone(1046.50, 260, 0.26)
            )
        )
    }

    private fun startAmbientLoop() {
        if (ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            val chords = listOf(220.0, 261.63, 293.66, 246.94)
            var idx = 0
            while (isActive && ambientEnabled) {
                val freq = chords[idx % chords.size]
                idx++
                playSoftPad(freq, 2200, 0.035)
                delay(2800)
            }
        }
    }

    private fun stopAmbientLoop() {
        ambientJob?.cancel()
        ambientJob = null
    }

    private fun playToneSequence(tones: List<Tone>) {
        scope.launch {
            val totalSamples = tones.sumOf { (it.durationMs * sampleRate) / 1000 }
            val pcm = ShortArray(totalSamples)
            var offset = 0
            for (tone in tones) {
                val count = (tone.durationMs * sampleRate) / 1000
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-4.5 * i.toDouble() / count.coerceAtLeast(1))
                    val attack = if (i < 80) i / 80.0 else 1.0
                    val sample = sin(2.0 * PI * tone.freqHz * t) * tone.volume * env * attack
                    pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                        Short.MIN_VALUE.toInt(),
                        Short.MAX_VALUE.toInt()
                    ).toShort()
                }
                offset += count
            }
            writePcm(pcm)
        }
    }

    private fun playSoftPad(freqHz: Double, durationMs: Int, volume: Double) {
        val count = (durationMs * sampleRate) / 1000
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = sin(PI * i.toDouble() / count.coerceAtLeast(1))
            val s = (sin(2.0 * PI * freqHz * t) * 0.65 + sin(2.0 * PI * (freqHz * 1.5) * t) * 0.35) * volume * env
            pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(
                Short.MIN_VALUE.toInt(),
                Short.MAX_VALUE.toInt()
            ).toShort()
        }
        writePcm(pcm)
    }

    private fun writePcm(pcm: ShortArray) {
        runCatching {
            val byteLen = pcm.size * 2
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
                .setBufferSizeInBytes(byteLen.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        stopAmbientLoop()
        scope.cancel()
    }

    private data class Tone(val freqHz: Double, val durationMs: Int, val volume: Double)
}
