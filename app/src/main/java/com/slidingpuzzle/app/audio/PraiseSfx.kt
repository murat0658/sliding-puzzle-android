package com.slidingpuzzle.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.slidingpuzzle.app.presentation.PraiseKind
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.sin

/**
 * Short synthesized chirps — no bundled audio assets.
 * Plays on a background thread so the UI never blocks.
 */
class PraiseSfx {

    private val enabled = AtomicBoolean(true)
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "praise-sfx").apply { isDaemon = true }
    }

    fun setEnabled(value: Boolean) {
        enabled.set(value)
    }

    fun play(kind: PraiseKind) {
        if (!enabled.get()) return
        val pattern = when (kind) {
            PraiseKind.Awesome -> listOf(523.25 to 90, 659.25 to 110) // C5 E5
            PraiseKind.Excellent -> listOf(587.33 to 80, 739.99 to 90, 880.0 to 120) // D5 F#5 A5
            PraiseKind.Brilliant -> listOf(659.25 to 70, 830.61 to 80, 987.77 to 90, 1174.66 to 130)
            PraiseKind.Win -> listOf(
                523.25 to 100,
                659.25 to 100,
                783.99 to 100,
                1046.5 to 220,
            )
        }
        runCatching {
            executor.execute {
                if (!enabled.get()) return@execute
                pattern.forEach { (freq, ms) ->
                    if (!enabled.get()) return@execute
                    playTone(freq, ms)
                }
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        val sampleRate = 22_050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(count)
        val twoPiF = 2.0 * PI * freqHz / sampleRate
        val attack = (count * 0.08).toInt().coerceAtLeast(1)
        val release = (count * 0.25).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val env = when {
                i < attack -> i.toDouble() / attack
                i > count - release -> (count - i).toDouble() / release
                else -> 1.0
            }.coerceIn(0.0, 1.0)
            val sample = (sin(twoPiF * i) * env * 0.28 * Short.MAX_VALUE).toInt()
            buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        enabled.set(false)
        executor.shutdownNow()
    }
}
