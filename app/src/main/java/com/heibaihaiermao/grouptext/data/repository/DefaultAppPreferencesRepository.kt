package com.heibaihaiermao.grouptext.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.heibaihaiermao.grouptext.domain.model.AppPreferences
import com.heibaihaiermao.grouptext.domain.model.SimSelectionMode
import com.heibaihaiermao.grouptext.domain.repository.AppPreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefaultAppPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : AppPreferencesRepository {

    override val preferences: Flow<AppPreferences> = dataStore.data.map { stored ->
        val mode = stored[SIM_SELECTION_MODE_KEY]
            ?.let { value -> runCatching { SimSelectionMode.valueOf(value) }.getOrNull() }
            ?: SimSelectionMode.DEVICE_DEFAULT
        val subscriptionId = stored[EXPLICIT_SUBSCRIPTION_ID_KEY]

        // Invalid/incomplete stored selection is treated as Device default, never an implicit SIM choice.
        val safeMode = if (mode == SimSelectionMode.EXPLICIT_SUBSCRIPTION && subscriptionId == null) {
            SimSelectionMode.DEVICE_DEFAULT
        } else {
            mode
        }
        val defaultCountry = stored[DEFAULT_COUNTRY_ISO_KEY]
            ?.takeIf { it.matches(Regex("^[A-Z]{2}$")) }
            ?: AppPreferences.DEFAULT_COUNTRY_ISO
        AppPreferences(
            defaultCountryIso = defaultCountry,
            simSelectionMode = safeMode,
            explicitSubscriptionId = if (safeMode == SimSelectionMode.EXPLICIT_SUBSCRIPTION) subscriptionId else null
        )
    }

    override suspend fun setDefaultCountryIso(isoRegionCode: String) {
        require(isoRegionCode.matches(Regex("^[A-Z]{2}$"))) {
            "Use a two-letter uppercase ISO country/region code"
        }
        dataStore.edit { it[DEFAULT_COUNTRY_ISO_KEY] = isoRegionCode }
    }

    override suspend fun setSimSelection(mode: SimSelectionMode, subscriptionId: Int?) {
        require(subscriptionId == null || subscriptionId >= 0) {
            "Subscription ID must be non-negative"
        }
        require(
            (mode == SimSelectionMode.EXPLICIT_SUBSCRIPTION) == (subscriptionId != null)
        ) {
            "Explicit SIM selection requires a subscription ID; Device default must not include one"
        }
        dataStore.edit { preferences ->
            preferences[SIM_SELECTION_MODE_KEY] = mode.name
            if (subscriptionId == null) {
                preferences.remove(EXPLICIT_SUBSCRIPTION_ID_KEY)
            } else {
                preferences[EXPLICIT_SUBSCRIPTION_ID_KEY] = subscriptionId
            }
        }
    }

    private companion object {
        val DEFAULT_COUNTRY_ISO_KEY = stringPreferencesKey("default_country_iso")
        val SIM_SELECTION_MODE_KEY = stringPreferencesKey("sim_selection_mode")
        val EXPLICIT_SUBSCRIPTION_ID_KEY = intPreferencesKey("explicit_subscription_id")
    }
}
