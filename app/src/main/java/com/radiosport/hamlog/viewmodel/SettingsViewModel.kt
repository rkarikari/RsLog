package com.radiosport.hamlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiosport.hamlog.data.model.StationSettings
import com.radiosport.hamlog.data.prefs.PrefsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PrefsManager
) : ViewModel() {

    private val _callsign = MutableStateFlow("")
    val callsign: StateFlow<String> = _callsign.asStateFlow()

    private val _settings = MutableStateFlow(StationSettings())
    val settings: StateFlow<StationSettings> = _settings.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun setCallsign(call: String) {
        _callsign.value = call
        viewModelScope.launch {
            prefs.getSettingsFlow(call).collect { s -> _settings.value = s }
        }
    }

    fun update(block: StationSettings.() -> StationSettings) {
        _settings.update { block(it) }
    }

    fun save() {
        viewModelScope.launch {
            prefs.saveSettings(_callsign.value, _settings.value)
            _saved.value = true
        }
    }

    fun clearSaved() { _saved.value = false }
}
