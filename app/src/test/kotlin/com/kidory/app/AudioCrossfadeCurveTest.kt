package com.kidory.app

import com.kidory.app.domain.model.AmbientMood
import com.kidory.app.engine.AmbientSynth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

class AudioCrossfadeCurveTest {
    @Test
    fun equalPowerCrossfadeMaintainsConstantCombinedEnergy() {
        for (i in 0..20) {
            val t = i / 20f
            val (outGain, inGain) = AmbientSynth.equalPowerGains(t)
            val energy = outGain * outGain + inGain * inGain
            assertEquals("Energy dip at t=$t", 1.0f, energy, 0.002f)
        }
        val (startOut, startIn) = AmbientSynth.equalPowerGains(0f)
        assertEquals(1f, startOut, 0.001f)
        assertEquals(0f, startIn, 0.001f)
        val (endOut, endIn) = AmbientSynth.equalPowerGains(1f)
        assertEquals(0f, endOut, 0.001f)
        assertEquals(1f, endIn, 0.001f)
    }

    @Test
    fun allSixAmbientSoundscapesAreNormalizedAndBounded() {
        assertEquals(6, AmbientMood.entries.size)
        AmbientMood.entries.forEach { mood ->
            val pcm = AmbientSynth.synthesizePcm(mood)
            assertEquals(AmbientSynth.SAMPLE_RATE * AmbientSynth.LOOP_SECONDS, pcm.size)
            var sqSum = 0.0
            var peak = 0f
            pcm.forEach { s ->
                assertFalse("NaN sample in $mood", s.isNaN())
                assertFalse("Infinite sample in $mood", s.isInfinite())
                val a = abs(s)
                if (a > peak) peak = a
                sqSum += s * s
            }
            val rms = sqrt(sqSum / pcm.size).toFloat()
            assertTrue("Clipped peak in $mood: $peak", peak <= 1.0f)
            assertTrue("RMS out of ambient target range in $mood: $rms", rms in 0.05f..0.18f)
        }
    }
}
