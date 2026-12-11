package com.example.readaway.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

data class AmbientTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconName: String
)

class AmbientPlayerManager {

    val tracks = listOf(
        AmbientTrack("rain", "Ploaie pe geam", "Sunet relaxant de ploaie de toamnă", "water_drop"),
        AmbientTrack("cafe", "Cafenea Liniștită", "Atmosferă caldă dintr-o cafenea boemă", "local_cafe"),
        AmbientTrack("fire", "Foc în șemineu", "Pocnete dulci și căldură de sobă", "local_fire_department"),
        AmbientTrack("piano", "Melodie Piano", "Armonii suave la pian pentru concentrare", "piano")
    )

    private val _currentTrack = MutableStateFlow(tracks[0])
    val currentTrack: StateFlow<AmbientTrack> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _volume = MutableStateFlow(0.7f) // 0.0 to 1.0
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _amplitudes = MutableStateFlow(FloatArray(16) { 0.1f })
    val amplitudes: StateFlow<FloatArray> = _amplitudes.asStateFlow()

    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun selectTrack(track: AmbientTrack) {
        if (_currentTrack.value.id != track.id) {
            _currentTrack.value = track
            if (_isPlaying.value) {
                stopPlayback()
                startPlayback()
            }
        }
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    fun playTrack(track: AmbientTrack) {
        selectTrack(track)
        if (!_isPlaying.value) {
            startPlayback()
        }
    }

    fun pause() {
        if (_isPlaying.value) {
            stopPlayback()
        }
    }

    fun setVolume(newVolume: Float) {
        val clamped = newVolume.coerceIn(0f, 1f)
        _volume.value = clamped
        audioTrack?.setVolume(clamped)
    }

    private fun startPlayback() {
        stopPlayback()
        _isPlaying.value = true

        val sampleRate = 22050
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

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
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.setVolume(_volume.value)
        track.play()

        synthJob = scope.launch {
            val trackId = _currentTrack.value.id
            val pcmBuffer = ShortArray(1024)
            var phase = 0.0
            var pianoNotePhase = 0.0
            var currentNoteIndex = 0
            val pianoFrequencies = doubleArrayOf(261.63, 329.63, 392.00, 523.25, 440.00, 349.23) // C4, E4, G4, C5, A4, F4
            var noteSampleCounter = 0

            var lastSample = 0.0 // Brown noise filter state

            while (isActive && _isPlaying.value) {
                for (i in pcmBuffer.indices) {
                    val sample: Double = when (trackId) {
                        "rain" -> {
                            // Brown noise + rain drops
                            val white = Random.nextDouble(-1.0, 1.0)
                            lastSample = (lastSample + (0.05 * white)) / 1.02
                            var rainVal = lastSample * 0.4
                            if (Random.nextDouble() < 0.003) {
                                rainVal += Random.nextDouble(0.2, 0.6)
                            }
                            rainVal
                        }
                        "fire" -> {
                            // Fire crackle: low frequency rumble + random sharp pops
                            val white = Random.nextDouble(-0.3, 0.3)
                            lastSample = (lastSample + (0.02 * white)) / 1.01
                            var crackle = lastSample * 0.5
                            if (Random.nextDouble() < 0.005) {
                                crackle += Random.nextDouble(-0.8, 0.8)
                            }
                            crackle
                        }
                        "cafe" -> {
                            // Soft cafe murmur and ambient warmth
                            val white = Random.nextDouble(-0.5, 0.5)
                            lastSample = (lastSample + (0.03 * white)) / 1.02
                            phase += 0.02
                            val hum = sin(phase) * 0.15
                            (lastSample * 0.35) + hum
                        }
                        "piano" -> {
                            // Soft piano note synthesis with decay
                            val freq = pianoFrequencies[currentNoteIndex]
                            pianoNotePhase += (2.0 * Math.PI * freq) / sampleRate
                            val env = (1.0 - (noteSampleCounter.toDouble() / (sampleRate * 1.2))).coerceAtLeast(0.0)
                            val noteSignal = (sin(pianoNotePhase) + 0.5 * sin(2.0 * pianoNotePhase)) * env * 0.4

                            noteSampleCounter++
                            if (noteSampleCounter >= sampleRate * 1.2) {
                                noteSampleCounter = 0
                                pianoNotePhase = 0.0
                                currentNoteIndex = (currentNoteIndex + 1) % pianoFrequencies.size
                            }
                            noteSignal
                        }
                        else -> 0.0
                    }

                    val clampedSample = sample.coerceIn(-1.0, 1.0)
                    pcmBuffer[i] = (clampedSample * 32767.0).toInt().toShort()
                }

                track.write(pcmBuffer, 0, pcmBuffer.size)

                // Update visualizer amplitudes
                val amps = FloatArray(16) { idx ->
                    val base = (0.2f + 0.8f * Random.nextFloat()).coerceIn(0.1f, 1.0f)
                    base * _volume.value
                }
                _amplitudes.value = amps
            }
        }
    }

    private fun stopPlayback() {
        _isPlaying.value = false
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {}
        audioTrack = null
        _amplitudes.value = FloatArray(16) { 0.05f }
    }

    fun release() {
        stopPlayback()
    }
}
