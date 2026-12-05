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
    @Test fun playbackProgressIsClampedAndUsesActualTrackPosition() {
        assertEquals(0.5f, HarshMotion.progress(30_000L, 60_000L), 0.0001f)
        assertEquals(0f, HarshMotion.progress(-2L, 60_000L), 0f)
        assertEquals(1f, HarshMotion.progress(90_000L, 60_000L), 0f)
        assertEquals(0f, HarshMotion.progress(100L, 0L), 0f)
    }

    @Test fun waveformBarsAreBoundedAndMoveOverTime() {
        for (i in 0..100) assertTrue(HarshMotion.bar(i, .7f) in .12f..1f)
        assertNotEquals(HarshMotion.bar(4, .1f), HarshMotion.bar(4, .8f))
    }

    @Test fun fullSpeedMakesOneTurnInTwentySeconds() {
        assertEquals(20_000L, HarshMotion.REVOLUTION_MS)
        var angle = 0f
        repeat(1000) { angle = HarshMotion.advance(angle, 20, 1f) }
        assertTrue("One revolution, observed $angle", angle < .05f || angle > 359.95f)
    }
    @Test fun constantSpeedIsLinear() {
        assertEquals(HarshMotion.advance(15f, 40, 1f), HarshMotion.advance(HarshMotion.advance(15f, 20, 1f), 20, 1f), .0001f)
    }
    @Test fun decelerationAdvancesLessThenPauseFreezesAtThatAngle() {
        val fast = HarshMotion.advance(145f, 16, 1f)
        val slow = HarshMotion.advance(145f, 16, .2f)
        assertTrue(slow in 145f..fast)
        assertEquals(slow, HarshMotion.advance(slow, 64, 0f), 0f)
        assertTrue(HarshMotion.advance(slow, 16, .2f) > slow)
    }
    @Test fun ringUsesActualPositionAndDuration() {
        assertEquals(.25f, HarshMotion.progress(30_000L, 120_000L), 0f)
        assertEquals(.75f, HarshMotion.progress(90_000L, 120_000L), 0f)
    }
    @Test fun seekUpdatesRingInBothDirections() {
        assertTrue(HarshMotion.progress(80L, 100L) > HarshMotion.progress(20L, 100L))
        assertEquals(.1f, HarshMotion.progress(10L, 100L), 0f)
    }
    @Test fun unknownDurationHasNoFakeProgress() {
        assertEquals(0f, HarshMotion.progress(100L, 0L), 0f)
        assertEquals(0f, HarshMotion.progress(100L, -1L), 0f)
    }
    @Test fun ringClampsInvalidPositionsAndAvoidsLongOverflow() {
        assertEquals(0f, HarshMotion.progress(-1L, 100L), 0f)
        assertEquals(1f, HarshMotion.progress(200L, 100L), 0f)
        assertEquals(1f, HarshMotion.progress(Long.MAX_VALUE, Long.MAX_VALUE), 0f)
    }
    @Test fun actualArtworkKeyChangesOnSongOrThumbnailChange() {
        assertNotEquals(HarshMotion.artworkKey("A", "coverA"), HarshMotion.artworkKey("B", "coverB"))
        assertNotEquals(HarshMotion.artworkKey("A", "old"), HarshMotion.artworkKey("A", "new"))
        assertNotEquals(HarshMotion.artworkKey("A", null), HarshMotion.artworkKey("B", null))
        assertEquals(HarshMotion.artworkKey("A", "cover"), HarshMotion.artworkKey("A", "cover"))
    }
}
