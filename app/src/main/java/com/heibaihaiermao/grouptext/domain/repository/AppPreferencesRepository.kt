package com.heibaihaiermao.grouptext.domain.repository

import com.heibaihaiermao.grouptext.domain.model.AppPreferences
import com.heibaihaiermao.grouptext.domain.model.SimSelectionMode
import kotlinx.coroutines.flow.Flow

interface AppPreferencesRepository {
    val preferences: Flow<AppPreferences>

    suspend fun setDefaultCountryIso(isoRegionCode: String)

    suspend fun setSimSelection(mode: SimSelectionMode, subscriptionId: Int? = null)
}
