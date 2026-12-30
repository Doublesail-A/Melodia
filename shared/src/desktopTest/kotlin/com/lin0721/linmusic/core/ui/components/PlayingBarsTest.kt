package com.lin0721.linmusic.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayingBarsTest {
    @Test
    fun keepsMovingThroughIntermediateHeightsAndAcrossLoopBoundary() {
        for (phase in listOf(0f, 0.1f)) {
            val before = barHeight(0, (phase + 0.999f) % 1f)
            val current = barHeight(0, phase)
            val after = barHeight(0, phase + 0.001f)
            assertTrue(current - before > 0.01f)
            assertEquals(current - before, after - current, 0.005f)
        }
    }

    @Test
    fun continuousLoopWithIndependentPeaks() {
        val peaks = (0..3).map { index ->
            val frames = (0..180).map { barHeight(index, it / 180f) }
            assertTrue(frames.all { it in 2.99f..24.01f })
            assertEquals(frames.first(), frames.last(), 0.001f)
            assertTrue(frames.zipWithNext().all { (a, b) -> kotlin.math.abs(a - b) < 1.5f })
            frames.indexOf(frames.max())
        }
        assertEquals(4, peaks.distinct().size)
    }
}
