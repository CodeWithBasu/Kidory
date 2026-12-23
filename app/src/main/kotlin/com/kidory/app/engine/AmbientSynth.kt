package com.kidory.app.engine

import com.kidory.app.domain.model.AmbientMood
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Pure-Kotlin DSP generator for seamless CC0-original ambient soundscape loops.
 * Generates 16 kHz mono PCM WAV loops with circular equal-power wrap and RMS normalization
 * (-20 dBFS target) so the APK carries ~0 KB of bundled audio files.
 */
object AmbientSynth {
    const val SAMPLE_RATE = 16_000
    const val LOOP_SECONDS = 6
    private const val SAMPLE_COUNT = SAMPLE_RATE * LOOP_SECONDS
    private const val OVERLAP_SAMPLES = SAMPLE_RATE
    private const val TARGET_RMS = 0.10f

    /** Equal-power crossfade pair (outGain, inGain) so energy stays constant (cos^2 + sin^2 = 1). */
    fun equalPowerGains(progress: Float): Pair<Float, Float> {
        val t = progress.coerceIn(0f, 1f)
        return cos(t * PI * 0.5).toFloat() to sin(t * PI * 0.5).toFloat()
    }

    fun synthesizePcm(mood: AmbientMood): FloatArray {
        val rng = Random(mood.ordinal * 7_919 + 42)
        val total = SAMPLE_COUNT + OVERLAP_SAMPLES
        val raw = when (mood) {
            AmbientMood.RAIN -> buildRain(total, rng)
            AmbientMood.FIRE -> buildFire(total, rng)
            AmbientMood.FOREST -> buildForest(total, rng)
            AmbientMood.OCEAN -> buildOcean(total, rng)
            AmbientMood.FLUTE -> buildFlute(total, rng)
            AmbientMood.VINTAGE -> buildVintage(total, rng)
        }

        val looped = FloatArray(SAMPLE_COUNT)
        for (i in 0 until SAMPLE_COUNT) looped[i] = raw[i]
        for (i in 0 until OVERLAP_SAMPLES) {
            val (fadeOut, fadeIn) = equalPowerGains(i.toFloat() / OVERLAP_SAMPLES)
            looped[i] = raw[i] * fadeIn + raw[SAMPLE_COUNT + i] * fadeOut
        }

        var sum = 0.0
        for (s in looped) sum += s
        val mean = (sum / looped.size).toFloat()
        var sqSum = 0.0
        for (i in looped.indices) {
            val centered = looped[i] - mean
            looped[i] = centered
            sqSum += centered * centered
        }
        val rms = sqrt(sqSum / looped.size).toFloat().coerceAtLeast(1e-5f)
        val gain = (TARGET_RMS / rms).coerceAtMost(4.0f)
        for (i in looped.indices) {
            looped[i] = tanh((looped[i] * gain).toDouble()).toFloat()
        }
        return looped
    }

    fun writeWavIfMissing(mood: AmbientMood, cacheDir: File): File {
        val dir = File(cacheDir, "ambient_loops").apply { mkdirs() }
        val file = File(dir, "${mood.name.lowercase()}_v2.wav")
        if (file.exists() && file.length() > 44L) return file

        val samples = synthesizePcm(mood)
        val dataBytes = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataBytes)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataBytes)
        }.array()

        val pcmBuffer = ByteBuffer.allocate(dataBytes).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            pcmBuffer.putShort((s.coerceIn(-1f, 1f) * 32_767f).toInt().toShort())
        }

        val tmp = File(dir, "${file.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(header)
            out.write(pcmBuffer.array())
        }
        if (!tmp.renameTo(file)) {
            tmp.copyTo(file, overwrite = true)
            tmp.delete()
        }
        return file
    }

    private fun buildRain(n: Int, rng: Random): FloatArray {
        val out = FloatArray(n)
        val pink = PinkFilter()
        var lp = 0f
        var dropAmp = 0f
        var dropPhase = 0f
        var dropFreq = 1_100f
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            val base = pink.next(white)
            lp += 0.14f * (base - lp)
            val breeze = 0.85f + 0.15f * sin(2.0 * PI * i / SAMPLE_COUNT).toFloat()
            if (rng.nextFloat() < 0.00055f) {
                dropAmp = 0.18f + rng.nextFloat() * 0.25f
                dropFreq = 750f + rng.nextFloat() * 1_450f
                dropPhase = 0f
            }
            val drop = if (dropAmp > 0.001f) {
                dropPhase += (2.0 * PI * dropFreq / SAMPLE_RATE).toFloat()
                dropAmp *= 0.9965f
                sin(dropPhase) * dropAmp
            } else 0f
            out[i] = lp * 0.85f * breeze + base * 0.12f + drop * 0.4f
        }
        return out
    }

    private fun buildFire(n: Int, rng: Random): FloatArray {
        val out = FloatArray(n)
        var brown = 0f
        var lp = 0f
        var crackle = 0f
        var pop = 0f
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            brown = (brown + 0.03f * white).coerceIn(-1f, 1f)
            lp += 0.03f * (brown - lp)
            val flameLfo = 0.72f + 0.28f * sin(2.0 * PI * 2.0 * i / SAMPLE_COUNT).toFloat()
            if (rng.nextFloat() < 0.0009f) crackle = (0.35f + rng.nextFloat() * 0.6f) * (if (rng.nextBoolean()) 1f else -1f)
            if (rng.nextFloat() < 0.00018f) pop = 0.65f + rng.nextFloat() * 0.35f
            crackle *= 0.93f
            pop *= 0.985f
            out[i] = lp * 1.1f * flameLfo + ((white * abs(crackle)) + sin(i * 0.28f) * pop * 0.35f) * 0.55f
        }
        return out
    }

    private fun buildForest(n: Int, rng: Random): FloatArray {
        val out = FloatArray(n)
        val pink = PinkFilter()
        var lp = 0f
        var chirpTime = -1
        var chirpBase = 2_400f
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            val p = pink.next(white)
            val gust = 0.55f + 0.45f * sin(2.0 * PI * i / SAMPLE_COUNT).toFloat()
            lp += (0.04f + 0.055f * gust) * (p - lp)
            if (chirpTime < 0 && rng.nextFloat() < 0.00004f) {
                chirpTime = 0
                chirpBase = 1_900f + rng.nextFloat() * 900f
            }
            var chirp = 0f
            if (chirpTime >= 0) {
                val tSec = chirpTime.toFloat() / SAMPLE_RATE
                if (tSec < 0.14f) {
                    chirp = sin(2.0 * PI * (chirpBase + 260f * tSec * 7f) * tSec).toFloat() * sin(PI * (tSec / 0.14f)).toFloat() * 0.08f
                    chirpTime++
                } else chirpTime = -1
            }
            out[i] = lp * (0.65f + 0.35f * gust) + chirp
        }
        return out
    }

    private fun buildOcean(n: Int, rng: Random): FloatArray {
        val out = FloatArray(n)
        var brown = 0f
        var lp = 0f
        val pink = PinkFilter()
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            brown = (brown + 0.025f * white).coerceIn(-1f, 1f)
            val wave = 0.5f + 0.5f * sin(2.0 * PI * i / SAMPLE_COUNT - PI / 2.0).toFloat()
            val swell = wave * wave
            val foam = pink.next(white) * (0.12f + 0.28f * swell)
            lp += (0.025f + 0.09f * swell) * (brown - lp)
            out[i] = lp * (0.45f + 0.75f * swell) + foam * 0.32f
        }
        return out
    }

    /** Soft pentatonic bamboo bansuri tones over gentle river air for Mythic Epics. */
    private fun buildFlute(n: Int, rng: Random): FloatArray {
        val out = FloatArray(n)
        val pink = PinkFilter()
        var lp = 0f
        val notes = floatArrayOf(293.66f, 329.63f, 392.00f, 440.00f)
        val noteLen = SAMPLE_COUNT / 4
        var phase = 0.0
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            lp += 0.04f * (pink.next(white) - lp)
            val noteIdx = (i / noteLen) % notes.size
            val posInNote = (i % noteLen).toFloat() / noteLen
            val env = sin(PI * posInNote).toFloat().let { it * it }
            val vibrato = 1.0 + 0.0035 * sin(2.0 * PI * 4.5 * i / SAMPLE_RATE)
            phase += 2.0 * PI * notes[noteIdx] * vibrato / SAMPLE_RATE
            val fundamental = sin(phase).toFloat() * 0.42f
            val warmHarm = sin(phase * 2.0).toFloat() * 0.09f
            out[i] = (fundamental + warmHarm) * env * 0.55f + lp * 0.35f
        }
        return out
    }

    private fun buildVintage(n: Int, rng: Random): FloatArray {
        val out = FloatArray(n)
        val pink = PinkFilter()
        var lp = 0f
        val halfSec = SAMPLE_RATE / 2
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            lp += 0.05f * (pink.next(white) - lp)
            val pos = i % halfSec
            val isTick = (i / halfSec) % 2 == 0
            val tSec = pos.toFloat() / SAMPLE_RATE
            val tick = sin(2.0 * PI * (if (isTick) 980f else 810f) * tSec).toFloat() * exp(-tSec * 120.0).toFloat() * 0.14f
            val warmth = sin(2.0 * PI * 65.0 * i / SAMPLE_RATE).toFloat() * 0.015f
            out[i] = lp * 0.45f + tick + warmth
        }
        return out
    }

    private class PinkFilter {
        private var b0 = 0f; private var b1 = 0f; private var b2 = 0f
        private var b3 = 0f; private var b4 = 0f; private var b5 = 0f; private var b6 = 0f

        fun next(white: Float): Float {
            b0 = 0.99886f * b0 + white * 0.0555179f
            b1 = 0.99332f * b1 + white * 0.0750759f
            b2 = 0.96900f * b2 + white * 0.1538520f
            b3 = 0.86650f * b3 + white * 0.3104856f
            b4 = 0.55000f * b4 + white * 0.5329522f
            b5 = -0.7616f * b5 - white * 0.0168980f
            val out = b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362f
            b6 = white * 0.115926f
            return out * 0.11f
        }
    }
}
