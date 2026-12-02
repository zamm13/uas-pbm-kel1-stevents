package com.kelompok1.stevents.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class UserPreferencesRepository(private val context: Context) {
    private val THEME_KEY = stringPreferencesKey("theme_mode")
    private val DEFAULT_REMINDER_KEY = intPreferencesKey("default_reminder")
    private val ONBOARDING_KEY = booleanPreferencesKey("onboarding_completed")

    private val preferences: Flow<Preferences> = context.dataStore.data.catch { error ->
        if (error is IOException) {
            emit(emptyPreferences())
        } else {
            throw error
        }
    }

    val themeMode: Flow<ThemeMode> = preferences.map { prefs ->
        try {
            ThemeMode.valueOf(prefs[THEME_KEY] ?: ThemeMode.SYSTEM.name)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    }

    val defaultReminderMinutes: Flow<Int?> = preferences.map { prefs ->
        prefs[DEFAULT_REMINDER_KEY]
    }

    val onboardingCompleted: Flow<Boolean> = preferences.map { prefs ->
        prefs[ONBOARDING_KEY] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[THEME_KEY] = mode.name
        }
    }

    suspend fun setDefaultReminder(minutes: Int?) {
        context.dataStore.edit { prefs ->
            if (minutes != null) {
                prefs[DEFAULT_REMINDER_KEY] = minutes
            } else {
                prefs.remove(DEFAULT_REMINDER_KEY)
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_KEY] = completed
        }
    }
}
