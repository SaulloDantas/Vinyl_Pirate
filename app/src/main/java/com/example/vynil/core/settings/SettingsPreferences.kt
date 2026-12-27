package com.example.vynil.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vynil_settings"
)

@Singleton
class SettingsPreferences @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    val widgetEnabled: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[WIDGET_ENABLED] ?: true }

    suspend fun setWidgetEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[WIDGET_ENABLED] = enabled
        }
    }

    companion object {
        val WIDGET_ENABLED = booleanPreferencesKey("widget_enabled")
    }
}
