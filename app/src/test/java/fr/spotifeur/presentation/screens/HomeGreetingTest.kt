package fr.spotifeur.presentation.screens

import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class HomeGreetingTest {
    private fun expect(time: String, expected: HomeGreeting) = assertEquals(expected, HomeGreeting.at(LocalTime.parse(time)))
    @Test fun nightBeforeMorningBoundary() { expect("04:59:59.999999999", HomeGreeting.NIGHT) }
    @Test fun morningBeginsAtFive() { expect("05:00", HomeGreeting.MORNING) }
    @Test fun morningEndsBeforeNoon() { expect("11:59:59.999999999", HomeGreeting.MORNING) }
    @Test fun afternoonBeginsAtNoon() { expect("12:00", HomeGreeting.AFTERNOON) }
    @Test fun afternoonEndsBeforeSeventeen() { expect("16:59:59.999999999", HomeGreeting.AFTERNOON) }
    @Test fun eveningBeginsAtSeventeen() { expect("17:00", HomeGreeting.EVENING) }
    @Test fun eveningEndsBeforeTwentyOne() { expect("20:59:59.999999999", HomeGreeting.EVENING) }
    @Test fun nightBeginsAtTwentyOne() { expect("21:00", HomeGreeting.NIGHT) }
    @Test fun midnightAndEndOfDayAreNight() { expect("00:00", HomeGreeting.NIGHT); expect("23:59:59.999999999", HomeGreeting.NIGHT) }
    @Test fun sameInstantUsesActualClockZoneRatherThanUtc() {
        val instant = Instant.parse("2026-12-04T00:00:00Z")
        assertEquals(HomeGreeting.NIGHT, HomeGreeting.now(Clock.fixed(instant, ZoneId.of("UTC"))))
        assertEquals(HomeGreeting.MORNING, HomeGreeting.now(Clock.fixed(instant, ZoneId.of("Asia/Kolkata"))))
        // Midnight UTC is 16:00 on the previous day in Los Angeles (PST).
        assertEquals(HomeGreeting.AFTERNOON, HomeGreeting.now(Clock.fixed(instant, ZoneId.of("America/Los_Angeles"))))
    }
    @Test fun refreshAtBoundaryChangesGreeting() {
        val zone = ZoneId.of("Asia/Kolkata")
        assertEquals(HomeGreeting.MORNING, HomeGreeting.now(Clock.fixed(Instant.parse("2026-12-04T06:29:59Z"), zone)))
        assertEquals(HomeGreeting.AFTERNOON, HomeGreeting.now(Clock.fixed(Instant.parse("2026-12-04T06:30:00Z"), zone)))
    }
    @Test fun everyMinuteInDayBelongsToExactlyTheRequestedWindow() {
        for (minute in 0 until 1440) {
            val expected = when (minute) {
                in 300..719 -> HomeGreeting.MORNING
                in 720..1019 -> HomeGreeting.AFTERNOON
                in 1020..1259 -> HomeGreeting.EVENING
                else -> HomeGreeting.NIGHT
            }
            assertEquals("Minute $minute", expected, HomeGreeting.at(LocalTime.of(minute / 60, minute % 60)))
        }
    }
}
