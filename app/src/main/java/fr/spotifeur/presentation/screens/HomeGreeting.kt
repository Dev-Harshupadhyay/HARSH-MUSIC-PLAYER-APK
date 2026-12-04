package fr.spotifeur.presentation.screens

import java.time.LocalTime

/** Greeting windows use the device's current local clock and timezone. */
internal data class HomeGreeting(val text: String, val emoji: String)

internal fun homeGreetingAt(hour: Int): HomeGreeting = when (hour.coerceIn(0, 23)) {
    in 5..11 -> HomeGreeting("Good Morning", "👋")
    in 12..16 -> HomeGreeting("Good Afternoon", "☀️")
    in 17..20 -> HomeGreeting("Good Evening", "🌆")
    else -> HomeGreeting("Good Night", "🌙")
}

internal fun currentHomeGreeting(): HomeGreeting = homeGreetingAt(LocalTime.now().hour)
