package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight offline SFX-only synthesizer (NO background music/BGM so children stay focused).
 * Generates soft, child-friendly retro tones for:
 * sfx_tap, sfx_dialog, sfx_correct, sfx_wrong_soft, and sfx_victory.
 */
object SfxManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var isMuted: Boolean = false

    fun playTap() = playNotes(listOf(587.33 to 45))
    fun playDialog() = playNotes(listOf(440.0 to 40, 523.25 to 55))
    fun playCorrect() = playNotes(listOf(523.25 to 65, 659.25 to 65, 783.99 to 110))
    fun playWrongSoft() = playNotes(listOf(329.63 to 90, 293.66 to 120))
    fun playVictory() = playNotes(
        listOf(
            523.25 to 80,
            659.25 to 80,
            783.99 to 90,
            1046.50 to 190
        )
    )

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        if (isMuted) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@launch

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        // Soft envelope (attack & gentle release) so sounds never startle children
                        val env = when {
                            i < count * 0.12 -> i / (count * 0.12)
                            i > count * 0.72 -> (count - i) / (count * 0.28)
                            else -> 1.0
                        }.coerceIn(0.0, 1.0)
                        // Warm triangle/sine blend
                        val wave = 0.75 * sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                        pcm[offset + i] = (wave * env * 6500.0).toInt().toShort()
                    }
                    offset += count
                }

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
                track.play()
                val totalMs = notes.sumOf { it.second }.toLong()
                kotlinx.coroutines.delay(totalMs + 60L)
                track.stop()
                track.release()
            }
        }
    }
}
