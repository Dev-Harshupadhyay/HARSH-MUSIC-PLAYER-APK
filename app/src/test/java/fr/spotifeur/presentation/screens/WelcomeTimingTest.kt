package fr.spotifeur.presentation.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class WelcomeTimingTest {
    @Test fun launchHasShortAutomaticThemeStartupBudget() {
        assertEquals(1_000L, WelcomeTiming.DURATION_MS)
    }

    @Test fun foregroundTimeConsumesOnlyRemainingBudget() {
        assertEquals(1_500L, WelcomeTiming.remaining(2_500L, 1_000L))
        assertEquals(750L, WelcomeTiming.remaining(1_500L, 750L))
    }

    @Test fun delayedFrameClampsToComplete() {
        assertEquals(0L, WelcomeTiming.remaining(100L, 125L))
    }

    @Test fun completedWelcomeNeverRestarts() {
        assertEquals(0L, WelcomeTiming.remaining(0L, 25L))
    }

    @Test fun clockCannotIncreaseBudget() {
        assertEquals(1_000L, WelcomeTiming.remaining(1_000L, -100L))
    }
}
