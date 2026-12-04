package fr.spotifeur.presentation.components.player

import org.junit.Assert.*
import org.junit.Test

class HarshMotionTest {
    @Test fun pauseKeepsTheCurrentAngle() { assertEquals(147f, HarshMotion.advance(147f, 16, 0f), 0f) }
    @Test fun resumeContinuesRatherThanResetting() { assertTrue(HarshMotion.advance(147f, 16, 1f) > 147f) }
    @Test fun angleWrapsAndLongBackgroundFramesAreClamped() {
        assertTrue(HarshMotion.advance(359.9f, 16, 1f) < 1f)
        assertEquals(HarshMotion.advance(20f, 64, 1f), HarshMotion.advance(20f, 60000, 1f), 0f)
    }
    @Test fun negativeElapsedTimeCannotRotateBackward() { assertEquals(40f, HarshMotion.advance(40f, -1, 1f), 0f) }
    @Test fun waveformBarsAreBoundedAndMoveOverTime() {
        for (i in 0..100) assertTrue(HarshMotion.bar(i, .7f) in .12f..1f)
        assertNotEquals(HarshMotion.bar(4, .1f), HarshMotion.bar(4, .8f))
    }
}
