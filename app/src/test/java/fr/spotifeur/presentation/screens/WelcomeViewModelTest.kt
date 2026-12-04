package fr.spotifeur.presentation.screens

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.*
import org.junit.Test

class WelcomeViewModelTest {
    @Test fun newLaunchStartsEnglishAndVisible() {
        val model = WelcomeViewModel(SavedStateHandle())
        assertEquals(2_500L, model.remaining.value)
        assertFalse(model.hindi.value)
    }

    @Test fun restorationContinuesRemainingTimeAndLanguage() {
        val saved = SavedStateHandle()
        val first = WelcomeViewModel(saved)
        first.advance(1_200L)
        first.toggleLanguage()
        val restored = WelcomeViewModel(saved)
        assertEquals(1_300L, restored.remaining.value)
        assertTrue(restored.hindi.value)
    }

    @Test fun restoredCompletedLaunchDoesNotShowWelcomeAgain() {
        val restored = WelcomeViewModel(SavedStateHandle(mapOf("welcome_remaining" to 0L)))
        assertEquals(0L, restored.remaining.value)
    }

    @Test fun languageCanSwitchBackWithoutResettingTimer() {
        val model = WelcomeViewModel(SavedStateHandle())
        model.advance(500L)
        model.toggleLanguage()
        model.toggleLanguage()
        assertFalse(model.hindi.value)
        assertEquals(2_000L, model.remaining.value)
    }

    @Test fun explicitLanguageSelectionIsNotAnOppositeToggle() {
        val model = WelcomeViewModel(SavedStateHandle())
        model.selectLanguage(true)
        model.selectLanguage(true)
        assertTrue(model.hindi.value)
        model.selectLanguage(false)
        model.selectLanguage(false)
        assertFalse(model.hindi.value)
    }

    @Test fun popupDismissalSurvivesActivityRecreationButNotANewLaunch() {
        val saved = SavedStateHandle()
        WelcomeViewModel(saved).dismissPopup()
        assertTrue(WelcomeViewModel(saved).popupDismissed.value)
        assertFalse(WelcomeViewModel(SavedStateHandle()).popupDismissed.value)
    }


    @Test fun hiddenPopupPreferenceIsSnapshottedOncePerLaunch() {
        val launch = WelcomeViewModel(SavedStateHandle())
        launch.initializePopup(true)
        assertTrue(launch.popupDismissed.value)
        launch.initializePopup(false)
        assertTrue(launch.popupDismissed.value)
    }

    @Test fun reenabledPopupAppearsOnlyOnANewLaunch() {
        val launch = WelcomeViewModel(SavedStateHandle())
        launch.initializePopup(false)
        assertFalse(launch.popupDismissed.value)
        launch.dismissPopup()
        launch.initializePopup(false)
        assertTrue(launch.popupDismissed.value)
        val newLaunch = WelcomeViewModel(SavedStateHandle())
        newLaunch.initializePopup(false)
        assertFalse(newLaunch.popupDismissed.value)
    }

    @Test fun completedOnboardingSkipsIntroBeforeTheFirstUiFrame() {
        val launch = WelcomeViewModel(SavedStateHandle())
        launch.initializePopup(hidden = true, completed = true)
        assertEquals(0L, launch.remaining.value)
        assertTrue(launch.popupDismissed.value)
    }

}
