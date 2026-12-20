package com.heibaihaiermao.grouptext.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.AppPreferences
import com.heibaihaiermao.grouptext.domain.model.SimSelectionMode
import com.heibaihaiermao.grouptext.domain.repository.AppPreferencesRepository
import com.heibaihaiermao.grouptext.platform.subscriptions.ActiveSubscription
import com.heibaihaiermao.grouptext.platform.subscriptions.SubscriptionProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: AppPreferencesRepository,
    private val subscriptionProvider: SubscriptionProvider
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppPreferences()
    )

    private val _activeSubscriptions = MutableStateFlow<List<ActiveSubscription>>(emptyList())
    val activeSubscriptions: StateFlow<List<ActiveSubscription>> = _activeSubscriptions.asStateFlow()

    fun refreshActiveSubscriptions() {
        viewModelScope.launch {
            _activeSubscriptions.value = withContext(Dispatchers.IO) {
                subscriptionProvider.getActiveSubscriptions()
            }
        }
    }

    fun setDefaultCountryIso(isoRegionCode: String) {
        viewModelScope.launch {
            preferencesRepository.setDefaultCountryIso(isoRegionCode)
        }
    }

    fun useDeviceDefaultSim() {
        viewModelScope.launch {
            preferencesRepository.setSimSelection(SimSelectionMode.DEVICE_DEFAULT)
        }
    }

    fun selectSubscription(subscriptionId: Int) {
        viewModelScope.launch {
            preferencesRepository.setSimSelection(
                SimSelectionMode.EXPLICIT_SUBSCRIPTION,
                subscriptionId
            )
        }
    }
}