package fr.spotifeur.presentation.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeGreetingTest {
    @Test fun morningStartsAtFiveAndEndsBeforeNoon() {
        assertEquals(HomeGreeting("Good Morning", "👋"), homeGreetingAt(5))
        assertEquals(HomeGreeting("Good Morning", "👋"), homeGreetingAt(11))
    }

    @Test fun afternoonStartsAtNoonAndEndsBeforeFive() {
        assertEquals(HomeGreeting("Good Afternoon", "☀️"), homeGreetingAt(12))
        assertEquals(HomeGreeting("Good Afternoon", "☀️"), homeGreetingAt(16))
    }

    @Test fun eveningStartsAtFiveAndEndsBeforeNine() {
        assertEquals(HomeGreeting("Good Evening", "🌆"), homeGreetingAt(17))
        assertEquals(HomeGreeting("Good Evening", "🌆"), homeGreetingAt(20))
    }

    @Test fun nightCoversNinePmToFiveAm() {
        assertEquals(HomeGreeting("Good Night", "🌙"), homeGreetingAt(21))
        assertEquals(HomeGreeting("Good Night", "🌙"), homeGreetingAt(4))
    }
}
