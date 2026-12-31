package com.d9tilov.android.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.d9tilov.android.core.constants.DataConstants.DATA_STORE_NAME
import com.d9tilov.android.core.constants.DataConstants.STORE_NAME

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    DATA_STORE_NAME,
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, STORE_NAME)) },
)

fun PreferencesStore(context: Context): PreferencesStore = PreferencesStore(context.dataStore)
