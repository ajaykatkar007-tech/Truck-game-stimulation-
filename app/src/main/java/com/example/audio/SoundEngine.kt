package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Lightweight procedural audio engine synthesizing:
 * - Warm diesel engine rumble scaled by RPM
 * - Iconic Indian dual-tone air horn
 * - FASTag beep / delivery fanfare / indicator tick / brake air hiss
 * Zero bundled audio files or permissions required.
 */
class SoundEngine {
  private val sampleRate = 22050
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  @Volatile private var enabled = true
  @Volatile private var driving = false
  @Volatile private var hornActive = false
  @Volatile private var currentRpm = 850f
  @Volatile private var radioIndex = 0 // 0 off, 1 bhajan, 2 retro, 3 folk

  private var audioJob: Job? = null
  private var oneShotCue: OneShotCue? = null

  private enum class OneShotCue(val freqs: FloatArray, val durMs: Int) {
    TOLL_BEEP(floatArrayOf(1320f, 1760f), 110),
    TICK(floatArrayOf(680f), 26),
    GEAR(floatArrayOf(190f, 140f), 55),
    CASH(floatArrayOf(523f, 659f, 784f, 1046f), 130),
    ALERT(floatArrayOf(440f, 320f), 140),
  }

  fun start() {
    if (audioJob != null) return
    audioJob =
      scope.launch {
        val minBuf =
          AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
          )
        val bufferSamples = 512
        val byteBufSize = maxOf(minBuf, bufferSamples * 4)
        val track =
          try {
            AudioTrack.Builder()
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
              .setBufferSizeInBytes(byteBufSize)
              .setTransferMode(AudioTrack.MODE_STREAM)
              .build()
          } catch (_: Throwable) {
            return@launch
          }

        val samples = ShortArray(bufferSamples)
        var enginePhase = 0.0
        var subPhase = 0.0
        var hornPhase1 = 0.0
        var hornPhase2 = 0.0
        var radioPhase = 0.0
        var radioTimer = 0.0
        var cuePhase = 0.0
        var cueIndex = 0
        var cueRemaining = 0
        var activeCue: OneShotCue? = null

        val bhajanNotes = floatArrayOf(261.6f, 293.6f, 329.6f, 392.0f, 440.0f, 392.0f)
        val retroNotes = floatArrayOf(329.6f, 392.0f, 493.8f, 440.0f, 392.0f, 349.2f)
        val folkNotes = floatArrayOf(293.6f, 349.2f, 392.0f, 440.0f, 523.2f, 440.0f)

        try {
          track.play()
          while (isActive) {
            if (!enabled || (!driving && !hornActive && oneShotCue == null && activeCue == null)) {
              delay(45)
              continue
            }

            if (activeCue == null && oneShotCue != null) {
              val nextCue = oneShotCue
              oneShotCue = null
              if (nextCue != null) {
                activeCue = nextCue
                cueIndex = 0
                cueRemaining = (nextCue.durMs * sampleRate) / 1000
                cuePhase = 0.0
              }
            }

            val baseEngineFreq = 34.0 + (currentRpm.coerceIn(700f, 2800f) / 2800.0) * 62.0
            val hornNow = hornActive
            val driveNow = driving

            for (i in samples.indices) {
              var mix = 0.0
              if (driveNow) {
                enginePhase += 2.0 * PI * baseEngineFreq / sampleRate
                subPhase += 2.0 * PI * (baseEngineFreq * 2.0) / sampleRate
                mix += (sin(enginePhase) * 0.14 + sin(subPhase) * 0.06)

                if (radioIndex > 0) {
                  radioTimer += 1.0 / sampleRate
                  val scale =
                    when (radioIndex) {
                      1 -> bhajanNotes
                      2 -> retroNotes
                      else -> folkNotes
                    }
                  val noteDur = if (radioIndex == 3) 0.24 else 0.48
                  val noteFreq = scale[((radioTimer / noteDur).toInt()) % scale.size].toDouble()
                  radioPhase += 2.0 * PI * noteFreq / sampleRate
                  mix += sin(radioPhase) * 0.045
                }
              }

              if (hornNow) {
                // Iconic dual-tone Indian truck air horn (F4 + A4 harmonic richness)
                hornPhase1 += 2.0 * PI * 349.2 / sampleRate
                hornPhase2 += 2.0 * PI * 440.0 / sampleRate
                val h =
                  (sin(hornPhase1) + 0.35 * sin(hornPhase1 * 2.0) + sin(hornPhase2) + 0.3 * sin(hornPhase2 * 2.0))
                mix += h * 0.22
              }

              val cue = activeCue
              if (cue != null) {
                val freq = cue.freqs[cueIndex].toDouble()
                cuePhase += 2.0 * PI * freq / sampleRate
                mix += sin(cuePhase) * 0.24
                cueRemaining--
                if (cueRemaining <= 0) {
                  cueIndex++
                  if (cueIndex >= cue.freqs.size) {
                    activeCue = null
                  } else {
                    cueRemaining = (cue.durMs * sampleRate) / 1000
                  }
                }
              }

              samples[i] = (mix.coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt().toShort()
            }

            track.write(samples, 0, samples.size)
          }
        } catch (_: Throwable) {
          // Audio gracefully disabled if emulator audio device refuses track
        } finally {
          try {
            track.stop()
            track.release()
          } catch (_: Throwable) {
          }
        }
      }
  }

  fun update(enabled: Boolean, driving: Boolean, rpm: Float, hornActive: Boolean, radioIndex: Int) {
    this.enabled = enabled
    this.driving = driving
    this.currentRpm = rpm
    this.hornActive = hornActive
    this.radioIndex = radioIndex
  }

  fun playTollBeep() {
    if (enabled) oneShotCue = OneShotCue.TOLL_BEEP
  }

  fun playTick() {
    if (enabled) oneShotCue = OneShotCue.TICK
  }

  fun playGearClunk() {
    if (enabled) oneShotCue = OneShotCue.GEAR
  }

  fun playCash() {
    if (enabled) oneShotCue = OneShotCue.CASH
  }

  fun playAlert() {
    if (enabled) oneShotCue = OneShotCue.ALERT
  }

  fun release() {
    audioJob?.cancel()
    audioJob = null
    scope.cancel()
  }
}
