package com.example.vynil.presentation.settings

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vynil.core.settings.SettingsPreferences
import com.example.vynil.core.widget.VynilWidgetActions
import com.example.vynil.core.widget.VynilWidgetActionsReceiver
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsPreferences: SettingsPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsPreferences.widgetEnabled.collect { enabled ->
                _uiState.update { it.copy(widgetEnabled = enabled) }
            }
        }
    }

    fun setWidgetEnabled(enabled: Boolean) {
        _uiState.update { it.copy(widgetEnabled = enabled, error = null) }
        viewModelScope.launch {
            runCatching {
                settingsPreferences.setWidgetEnabled(enabled)
            }.onFailure {
                _uiState.update {
                    it.copy(
                        widgetEnabled = !enabled,
                        error = "Não foi possível salvar a preferência do widget."
                    )
                }
            }
            refreshWidgets()
        }
    }

    fun refreshWidgets() {
        context.sendBroadcast(
            Intent(context, VynilWidgetActionsReceiver::class.java)
                .setAction(VynilWidgetActions.ACTION_UPDATE)
        )
    }
}
