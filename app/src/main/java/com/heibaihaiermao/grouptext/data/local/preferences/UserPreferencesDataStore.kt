package com.heibaihaiermao.grouptext.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private val Context.groupTextPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "grouptext_preferences"
)

fun Context.userPreferencesDataStore(): DataStore<Preferences> = groupTextPreferencesDataStore
