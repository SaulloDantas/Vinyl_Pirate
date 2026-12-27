package com.example.vynil.core.settings

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsPreferencesTest {

    private lateinit var preferences: SettingsPreferences
    private var initialValue: Boolean = true

    @Before
    fun setUp() = runBlocking {
        preferences = SettingsPreferences(ApplicationProvider.getApplicationContext())
        initialValue = preferences.widgetEnabled.first()
    }

    @After
    fun tearDown() = runBlocking {
        preferences.setWidgetEnabled(initialValue)
    }

    @Test
    fun widgetEnabledPersisteAlteracoesNoDataStore() = runBlocking {
        preferences.setWidgetEnabled(false)
        assertEquals(false, preferences.widgetEnabled.first())

        preferences.setWidgetEnabled(true)
        assertEquals(true, preferences.widgetEnabled.first())
    }

    @Test
    fun widgetEnabledPermiteDesativarEAtivarNovamente() = runBlocking {
        preferences.setWidgetEnabled(true)
        assertEquals(true, preferences.widgetEnabled.first())

        preferences.setWidgetEnabled(false)
        assertEquals(false, preferences.widgetEnabled.first())
    }
}
