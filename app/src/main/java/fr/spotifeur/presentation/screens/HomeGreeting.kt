package fr.spotifeur.presentation.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.Clock
import java.time.LocalTime

/** No cached timezone: the device's current zone is read afresh after resume/time broadcasts. */
internal enum class HomeGreeting(val label: String) {
    MORNING("Good Morning 👋"), AFTERNOON("Good Afternoon ☀️"),
    EVENING("Good Evening 🌆"), NIGHT("Good Night 🌙");

    companion object {
        fun at(time: LocalTime): HomeGreeting = when (time.hour) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            in 17..20 -> EVENING
            else -> NIGHT
        }
        fun now(clock: Clock = Clock.systemDefaultZone()): HomeGreeting = at(LocalTime.now(clock))
    }
}

/** Event-driven: no frame clock/polling timer; receiver is removed whenever Home is stopped. */
@Composable
internal fun rememberHomeGreeting(): HomeGreeting {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var greeting by remember { mutableStateOf(HomeGreeting.now()) }
    DisposableEffect(context, lifecycle) {
        fun refresh() { greeting = HomeGreeting.now() }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) { refresh() }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        var registered = false
        fun register() {
            if (!registered) {
                ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
                registered = true
            }
            refresh()
        }
        fun unregister() {
            if (registered) { context.unregisterReceiver(receiver); registered = false }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> register()
                Lifecycle.Event.ON_RESUME -> refresh()
                Lifecycle.Event.ON_STOP -> unregister()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) register()
        onDispose { lifecycle.removeObserver(observer); unregister() }
    }
    return greeting
}
