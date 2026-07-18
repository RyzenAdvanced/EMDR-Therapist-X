package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.sin
import kotlin.random.Random

enum class ASMRSoundType {
    NONE,
    BINAURAL_BEAT,  // Soothing 432Hz / 440Hz alpha-theta tone
    OCEAN_TIDES,     // Procedural ocean waves panning with the orb
    SOFT_RAIN        // Soothing rain crackles
}

class AudioEngine {
    private val sampleRate = 44100
    private var continuousTrack: AudioTrack? = null
    private var isPlayingContinuous = false
    private var soundType = ASMRSoundType.NONE
    private val audioScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var continuousJob: Job? = null
    
    // Low frequency oscillator for wave panning
    @Volatile
    var currentPan = 0.0f // -1.0f (Left) to 1.0f (Right)

    fun playBeep(panLeft: Float, panRight: Float) {
        val durationMs = 120
        val numSamples = durationMs * sampleRate / 1000
        val generatedSnd = ByteArray(4 * numSamples)
        val freqOfTone = 432.0 
        
        var idx = 0
        for (i in 0 until numSamples) {
            // Sine wave
            var dVal = sin(2 * Math.PI * i / (sampleRate / freqOfTone))
            
            // Apply quick fade in/out to prevent popping
            val fadeLen = numSamples / 6
            if (i < fadeLen) {
                dVal *= i.toDouble() / fadeLen
            } else if (i > numSamples - fadeLen) {
                dVal *= (numSamples - i).toDouble() / fadeLen
            }
            
            val val16L = (dVal * 20000 * panLeft).toInt().toShort()
            val val16R = (dVal * 20000 * panRight).toInt().toShort()
            
            generatedSnd[idx++] = (val16L.toInt() and 0x00ff).toByte()
            generatedSnd[idx++] = (val16L.toInt() and 0xff00 ushr 8).toByte()
            generatedSnd[idx++] = (val16R.toInt() and 0x00ff).toByte()
            generatedSnd[idx++] = (val16R.toInt() and 0xff00 ushr 8).toByte()
        }

        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(generatedSnd.size)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(generatedSnd, 0, generatedSnd.size)
            track.play()
            
            // Release after playing
            CoroutineScope(Dispatchers.IO).launch {
                delay(durationMs + 50L)
                track.release()
            }
        } catch (e: Exception) {
            Log.e("AudioEngine", "Beep error", e)
        }
    }

    fun startContinuousSound(type: ASMRSoundType) {
        if (soundType == type && isPlayingContinuous) return
        stopContinuousSound()
        
        soundType = type
        if (type == ASMRSoundType.NONE) return
        
        isPlayingContinuous = true
        continuousJob = audioScope.launch {
            runContinuousSynthesizer()
        }
    }

    fun stopContinuousSound() {
        isPlayingContinuous = false
        continuousJob?.cancel()
        continuousJob = null
        try {
            continuousTrack?.stop()
            continuousTrack?.release()
        } catch (e: Exception) {
            // ignore
        }
        continuousTrack = null
    }

    private suspend fun runContinuousSynthesizer() {
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ) * 2
        
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            continuousTrack = track
            track.play()

            val shortBuffer = ShortArray(bufferSize / 2)
            var phaseL = 0.0
            var phaseR = 0.0
            
            // Low-pass filter state for noise generation
            var lastNoiseL = 0.0
            var lastNoiseR = 0.0

            while (isPlayingContinuous && currentCoroutineContext().isActive) {
                val panValue = currentPan // Cache current pan value locally for this block
                
                // Panning factors
                val leftVol = ((1.0f - panValue) / 2.0f).coerceIn(0.1f, 0.9f)
                val rightVol = ((1.0f + panValue) / 2.0f).coerceIn(0.1f, 0.9f)

                for (i in shortBuffer.indices step 2) {
                    when (soundType) {
                        ASMRSoundType.BINAURAL_BEAT -> {
                            // Deep 432 Hz healing carrier frequency with 440 Hz on the right (8 Hz alpha beat)
                            val freqL = 216.0
                            val freqR = 224.0
                            phaseL += 2.0 * Math.PI * freqL / sampleRate
                            phaseR += 2.0 * Math.PI * freqR / sampleRate
                            
                            val sampleL = sin(phaseL) * 0.25
                            val sampleR = sin(phaseR) * 0.25
                            
                            shortBuffer[i] = (sampleL * 32767).toInt().toShort()
                            shortBuffer[i+1] = (sampleR * 32767).toInt().toShort()
                        }
                        ASMRSoundType.OCEAN_TIDES -> {
                            // Synthesize relaxing pink/brown noise modulated by our panning & waves
                            val rawNoiseL = (Random.nextDouble() * 2.0 - 1.0)
                            val rawNoiseR = (Random.nextDouble() * 2.0 - 1.0)
                            
                            // Low pass filter to create a warm ocean rumble instead of harsh white noise
                            lastNoiseL = lastNoiseL * 0.98 + rawNoiseL * 0.02
                            lastNoiseR = lastNoiseR * 0.98 + rawNoiseR * 0.02
                            
                            // Ocean swell sound level modulated slightly
                            val waveSwell = 0.4 + 0.1 * sin(phaseL)
                            phaseL += 2.0 * Math.PI * 0.2 / sampleRate // Slow 0.2 Hz cycle
                            
                            shortBuffer[i] = (lastNoiseL * 32767 * leftVol * waveSwell).toInt().toShort()
                            shortBuffer[i+1] = (lastNoiseR * 32767 * rightVol * waveSwell).toInt().toShort()
                        }
                        ASMRSoundType.SOFT_RAIN -> {
                            // Generate rain hiss using high pass filters and random tiny rain crackles
                            val rawNoise = (Random.nextDouble() * 2.0 - 1.0)
                            
                            // Modulated background hiss
                            lastNoiseL = lastNoiseL * 0.85 + rawNoise * 0.15
                            
                            // Crackle trigger
                            val isCrackleL = Random.nextDouble() > 0.9992
                            val isCrackleR = Random.nextDouble() > 0.9992
                            
                            var sampleL = lastNoiseL * 0.12
                            var sampleR = lastNoiseL * 0.12 // Share noise source but separate panned crackles
                            
                            if (isCrackleL) sampleL += (Random.nextDouble() * 0.4)
                            if (isCrackleR) sampleR += (Random.nextDouble() * 0.4)
                            
                            shortBuffer[i] = (sampleL * 32767 * leftVol).toInt().toShort()
                            shortBuffer[i+1] = (sampleR * 32767 * rightVol).toInt().toShort()
                        }
                        else -> {
                            shortBuffer[i] = 0
                            shortBuffer[i+1] = 0
                        }
                    }
                }
                
                track.write(shortBuffer, 0, shortBuffer.size)
                yield()
            }
        } catch (e: Exception) {
            Log.e("AudioEngine", "Continuous track error", e)
        }
    }
}
