package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * Native programmatic audio synthesizer for playing sound effects in WordWander.
 * Avoids any external assets/files by synthesizing clean sine-wave based digital audio.
 */
class AudioManager(context: Context) {
    private val TAG = "AudioManager"
    private val sampleRate = 44100
    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    enum class SoundType {
        NAV_CLICK,
        SELECTION_TICK,
        WORD_FOUND,
        PUZZLE_COMPLETE,
        PUZZLE_FAILURE,
        INVALID_SELECTION
    }

    /**
     * Plays a synthesized sound effect on a background thread.
     */
    fun playSound(type: SoundType, enabled: Boolean = true) {
        if (!enabled) return
        coroutineScope.launch {
            try {
                val buffer = when (type) {
                    SoundType.NAV_CLICK -> generateClickSound()
                    SoundType.SELECTION_TICK -> generateSelectionTick()
                    SoundType.WORD_FOUND -> generateWordFoundSound()
                    SoundType.PUZZLE_COMPLETE -> generatePuzzleCompleteSound()
                    SoundType.PUZZLE_FAILURE -> generatePuzzleFailureSound()
                    SoundType.INVALID_SELECTION -> generateInvalidSelectionSound()
                }
                playBuffer(buffer)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to play synthesized sound $type", e)
            }
        }
    }

    private fun playBuffer(buffer: ShortArray) {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val trackSize = maxOf(buffer.size, minBufferSize)
            val audioTrack = AudioTrack.Builder()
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
                .setBufferSizeInBytes(trackSize * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()

            // Automatically stop and release the AudioTrack once playback is finished
            audioTrack.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(track: AudioTrack?) {
                    try {
                        track?.stop()
                        track?.release()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error stopping or releasing track", e)
                    }
                }
                override fun onPeriodicNotification(track: AudioTrack?) {}
            })
            audioTrack.notificationMarkerPosition = buffer.size
        } catch (e: Exception) {
            Log.e(TAG, "Error writing or playing audio buffer", e)
        }
    }

    private fun generateClickSound(): ShortArray {
        // High frequency digital chirp, 80ms duration
        val duration = 0.08
        val numSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // frequency sweep from 1200Hz to 800Hz
            val freq = 1200.0 - (400.0 * (i.toDouble() / numSamples))
            val envelope = 1.0 - (i.toDouble() / numSamples) // linear fade-out
            buffer[i] = (sin(2.0 * Math.PI * freq * t) * 32767.0 * 0.25 * envelope).toInt().toShort()
        }
        return buffer
    }

    private fun generateSelectionTick(): ShortArray {
        // A single beautiful clean sine ping, 100ms duration at 880Hz (A5)
        val duration = 0.10
        val numSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(numSamples)
        val freq = 880.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // Exponential volume envelope for a nice pluck sound
            val envelope = Math.exp(-6.0 * (i.toDouble() / numSamples))
            buffer[i] = (sin(2.0 * Math.PI * freq * t) * 32767.0 * 0.35 * envelope).toInt().toShort()
        }
        return buffer
    }

    private fun generateWordFoundSound(): ShortArray {
        // Multi-tone chord arpeggio (C5 - E5 - G5 - C6), each tone 120ms
        val noteDur = 0.12
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val totalSamples = (sampleRate * noteDur * notes.size).toInt()
        val buffer = ShortArray(totalSamples)

        for (n in notes.indices) {
            val offset = (n * sampleRate * noteDur).toInt()
            val noteSamples = (sampleRate * noteDur).toInt()
            val freq = notes[n]
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = Math.exp(-4.0 * (i.toDouble() / noteSamples))
                val sampleVal = (sin(2.0 * Math.PI * freq * t) * 32767.0 * 0.35 * envelope).toInt()
                if (offset + i < totalSamples) {
                    buffer[offset + i] = sampleVal.toShort()
                }
            }
        }
        return buffer
    }

    private fun generatePuzzleCompleteSound(): ShortArray {
        // A major golden tri-chord cadence, full rich synthesized victory fanfare, 0.8s
        val duration = 0.8
        val numSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(numSamples)
        
        // Frequencies of a major C triad: C5 (523.25), E5 (659.25), G5 (783.99), C6 (1046.50)
        val freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val envelope = if (progress < 0.1) progress / 0.1 else 1.0 - (progress - 0.1) / 0.9 // linear attack, decay
            val t = i.toDouble() / sampleRate
            
            var mix = 0.0
            for (f in freqs) {
                mix += sin(2.0 * Math.PI * f * t)
            }
            // Average the waves and scale volume
            buffer[i] = (mix / freqs.size * 32767.0 * 0.4 * envelope).toInt().toShort()
        }
        return buffer
    }

    private fun generatePuzzleFailureSound(): ShortArray {
        // Sad low frequency drop
        val duration = 0.6
        val numSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / numSamples
            // frequency sweep from 250Hz down to 80Hz
            val freq = 250.0 - (170.0 * progress)
            val envelope = 1.0 - progress
            // combine a sine and square-ish wave for a more dramatic sad effect
            val sine = sin(2.0 * Math.PI * freq * t)
            val square = if (sine > 0) 1.0 else -1.0
            val mixed = (sine * 0.6) + (square * 0.4)
            buffer[i] = (mixed * 32767.0 * 0.2 * envelope).toInt().toShort()
        }
        return buffer
    }

    private fun generateInvalidSelectionSound(): ShortArray {
        // Short error buzzer, 150ms duration, low frequency square wave
        val duration = 0.15
        val numSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(numSamples)
        val freq = 130.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / numSamples
            val envelope = 1.0 - progress
            val sine = sin(2.0 * Math.PI * freq * t)
            // make a square wave for buzzer timbre
            val buzzer = if (sine > 0) 1.0 else -1.0
            buffer[i] = (buzzer * 32767.0 * 0.15 * envelope).toInt().toShort()
        }
        return buffer
    }
}
