package dev.pivisolutions.dictus.ime.language

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dev.pivisolutions.dictus.core.preferences.PreferenceKeys

/**
 * Atomically advances the keyboard language. The layout follows the new language's own one
 * (#134) through [KeyboardLayoutPreference.activate]; ASR remains independent.
 */
suspend fun cycleKeyboardLanguage(dataStore: DataStore<Preferences>, backwards: Boolean = false): SupportedLanguage {
    var selected = SupportedLanguage.FRENCH
    dataStore.edit { preferences ->
        selected = SupportedLanguage.fromCodeOrDefault(
            preferences[PreferenceKeys.KEYBOARD_LANGUAGE],
        ).let { if (backwards) it.previous() else it.next() }
        KeyboardLayoutPreference.activate(preferences, selected)
    }
    return selected
}

/** Switches the keyboard to [language], applying its own layout (#134); ASR stays independent. */
suspend fun selectKeyboardLanguage(dataStore: DataStore<Preferences>, language: SupportedLanguage) {
    dataStore.edit { preferences -> KeyboardLayoutPreference.activate(preferences, language) }
}
