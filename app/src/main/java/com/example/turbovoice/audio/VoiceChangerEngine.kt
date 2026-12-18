package com.example.turbovoice.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import com.example.turbovoice.model.VoicePreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class VoiceChangerEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var audioJob: Job? = null

    @Volatile
    private var pitchRate: Float = 1.00f

    @Volatile
    private var toneFreqHz: Int = 1800

    @Volatile
    private var activePreset: VoicePreset = VoicePreset.NORMAL

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    fun updateParameters(preset: VoicePreset, pitch: Float, freqHz: Int) {
        activePreset = preset
        pitchRate = pitch.coerceIn(0.65f, 1.45f)
        toneFreqHz = freqHz.coerceIn(350, 4500)
    }

    fun start(context: Context): Boolean {
        if (_isRunning.value) return true
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return false

        val sampleRate = 22050
        val minRecBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)
        val minPlayBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minRecBuf * 2
            )
        } catch (_: SecurityException) {
            return false
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minPlayBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            recorder.release()
            track.release()
            return false
        }

        _isRunning.value = true
        audioJob = scope.launch {
            val frameSize = 512
            val inputShorts = ShortArray(frameSize)
            val outputShorts = ShortArray(frameSize)

            // Dual-tap circular delay buffer for smooth real-time pitch shifting
            val pitchBufSize = 4096
            val pitchMask = pitchBufSize - 1
            val pitchRing = FloatArray(pitchBufSize)
            var writePos = 0
            var phase = 0f
            val grainWindow = 512f

            // Echo delay buffer (~240ms at 22050 Hz)
            val echoDelaySamples = (sampleRate * 0.24f).toInt()
            val echoRing = FloatArray(echoDelaySamples)
            var echoPos = 0

            // Biquad bandpass-blend filter state
            var x1 = 0f
            var x2 = 0f
            var y1 = 0f
            var y2 = 0f
            var robotPhase = 0.0

            try {
                recorder.startRecording()
                track.play()

                while (isActive && _isRunning.value) {
                    val readCount = recorder.read(inputShorts, 0, frameSize)
                    if (readCount <= 0) continue

                    val currentPitch = pitchRate
                    val currentPreset = activePreset
                    val currentFreq = toneFreqHz.toFloat()

                    // Compute biquad bandpass coefficients for Tone EQ
                    val w0 = (2.0 * PI * currentFreq / sampleRate).toFloat()
                    val cosW0 = cos(w0)
                    val alpha = sin(w0) / (2.0f * 1.15f)
                    val b0 = alpha
                    val b2 = -alpha
                    val a0 = 1.0f + alpha
                    val a1 = -2.0f * cosW0
                    val a2 = 1.0f - alpha

                    val nb0 = b0 / a0
                    val nb2 = b2 / a0
                    val na1 = a1 / a0
                    val na2 = a2 / a0

                    // Pitch rate step for dual-tap grain reader
                    val delayRate = 1.0f - currentPitch
                    var sumSq = 0.0

                    for (i in 0 until readCount) {
                        val drySample = inputShorts[i] / 32768.0f
                        pitchRing[writePos and pitchMask] = drySample

                        val pitched: Float
                        if (abs(currentPitch - 1.0f) < 0.02f) {
                            pitched = drySample
                        } else {
                            phase = (phase + delayRate / grainWindow)
                            if (phase >= 1.0f) phase -= 1.0f
                            if (phase < 0.0f) phase += 1.0f

                            val phase2 = (phase + 0.5f).let { if (it >= 1.0f) it - 1.0f else it }

                            val delay1 = phase * grainWindow
                            val delay2 = phase2 * grainWindow

                            val s1 = readInterpolated(pitchRing, writePos, delay1, pitchMask)
                            val s2 = readInterpolated(pitchRing, writePos, delay2, pitchMask)

                            val w1 = 0.5f * (1.0f - cos(2.0f * PI.toFloat() * phase))
                            val w2 = 1.0f - w1
                            pitched = s1 * w1 + s2 * w2
                        }
                        writePos++

                        // Tone EQ bandpass + dry blend
                        val bp = nb0 * pitched + nb2 * x2 - na1 * y1 - na2 * y2
                        x2 = x1
                        x1 = pitched
                        y2 = y1
                        y1 = bp
                        var processed = pitched * 0.45f + bp * 0.75f

                        // Robot ring modulation
                        if (currentPreset.isRobot) {
                            val mod = sin(robotPhase).toFloat()
                            robotPhase += 2.0 * PI * 48.0 / sampleRate
                            if (robotPhase > 2.0 * PI) robotPhase -= 2.0 * PI
                            processed = processed * 0.5f + (processed * mod) * 0.85f
                        }

                        // Hall echo delay line
                        val delayed = echoRing[echoPos]
                        if (currentPreset.isEcho) {
                            val wet = processed + delayed * 0.42f
                            echoRing[echoPos] = wet.coerceIn(-1f, 1f)
                            processed = wet
                        } else {
                            echoRing[echoPos] = 0f
                        }
                        echoPos = (echoPos + 1) % echoDelaySamples

                        val outSample = (processed * 1.15f).coerceIn(-0.98f, 0.98f)
                        sumSq += (outSample * outSample)
                        outputShorts[i] = (outSample * 32767.0f).toInt().toShort()
                    }

                    val rms = sqrt(sumSq / readCount).toFloat()
                    val normalizedLevel = min(1f, rms * 3.8f)
                    _audioLevel.value = normalizedLevel

                    track.write(outputShorts, 0, readCount)
                }
            } catch (_: Exception) {
                // Gracefully exit audio loop on teardown
            } finally {
                _isRunning.value = false
                _audioLevel.value = 0f
                runCatching { recorder.stop() }
                runCatching { recorder.release() }
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
        return true
    }

    fun stop() {
        _isRunning.value = false
        audioJob?.cancel()
        audioJob = null
        _audioLevel.value = 0f
    }

    private fun readInterpolated(
        ring: FloatArray,
        writePos: Int,
        delay: Float,
        mask: Int
    ): Float {
        val readPos = writePos - delay
        val idx0 = kotlin.math.floor(readPos).toInt()
        val frac = readPos - idx0
        val idx1 = idx0 + 1
        val v0 = ring[idx0 and mask]
        val v1 = ring[idx1 and mask]
        return v0 + (v1 - v0) * frac
    }
}
