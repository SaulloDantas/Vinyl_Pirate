package com.example.vynil.core.widget

import com.example.vynil.core.playback.PlaybackController
import com.example.vynil.core.settings.SettingsPreferences
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PlaybackEntryPoint {
    fun playbackController(): PlaybackController
    fun settingsPreferences(): SettingsPreferences
}
