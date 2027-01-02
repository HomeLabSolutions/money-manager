package com.d9tilov.android.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.d9tilov.android.core.constants.DataConstants.DATA_STORE_NAME
import com.d9tilov.android.core.constants.DataConstants.PREFERENCE_CLIENT_UID
import com.d9tilov.android.core.constants.DataConstants.PREFERENCE_INSIGHTS_CONSENT_UID
import com.d9tilov.android.core.constants.DataConstants.PREFERENCE_LAST_BACKUP_DATE
import com.d9tilov.android.core.constants.DataConstants.PREFERENCE_LOCAL_CURRENCY
import com.d9tilov.android.core.constants.DataConstants.UNKNOWN_BACKUP_DATE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

internal const val DATA_STORE_FILE_NAME = "$DATA_STORE_NAME.preferences_pb"

internal fun createPreferencesDataStore(
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
    producePath: () -> String,
): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        scope = scope,
        produceFile = { producePath().toPath() },
    )

class PreferencesStore(
    private val dataStore: DataStore<Preferences>,
) {
    val uid: Flow<String?> =
        dataStore.data.map { data -> data[PREFERENCE_CLIENT_UID_KEY] }

    val insightsConsentGranted: Flow<Boolean> =
        dataStore.data.map { data ->
            val currentUid = requireNotNull(data[PREFERENCE_CLIENT_UID_KEY])
            data[PREFERENCE_INSIGHTS_CONSENT_UID_KEY] == currentUid
        }

    val backupData: Flow<Long> =
        dataStore.data.map { data -> data[PREFERENCE_LAST_BACKUP_DATE_KEY] ?: UNKNOWN_BACKUP_DATE }

    suspend fun grantInsightsConsent() {
        dataStore.edit { preferences ->
            val currentUid = requireNotNull(preferences[PREFERENCE_CLIENT_UID_KEY])
            preferences[PREFERENCE_INSIGHTS_CONSENT_UID_KEY] = currentUid
        }
    }

    suspend fun updateUid(uid: String) {
        dataStore.edit { preferences -> preferences[PREFERENCE_CLIENT_UID_KEY] = uid }
    }

    suspend fun updateLastBackupDate(date: Long) {
        dataStore.edit { preferences -> preferences[PREFERENCE_LAST_BACKUP_DATE_KEY] = date }
    }

    suspend fun updateLocalCurrency(currencyCode: String) {
        dataStore.edit { preferences -> preferences[PREFERENCE_LOCAL_CURRENCY_KEY] = currencyCode }
    }

    suspend fun resetLocalCurrency() {
        dataStore.edit { preferences: MutablePreferences -> preferences.remove(PREFERENCE_LOCAL_CURRENCY_KEY) }
    }

    fun getLocalCurrency(): Flow<String?> = dataStore.data.map { data -> data[PREFERENCE_LOCAL_CURRENCY_KEY] }

    suspend fun clearAllData() {
        dataStore.edit { it.clear() }
    }

    companion object {
        private val PREFERENCE_INSIGHTS_CONSENT_UID_KEY = stringPreferencesKey(PREFERENCE_INSIGHTS_CONSENT_UID)
        private val PREFERENCE_LAST_BACKUP_DATE_KEY = longPreferencesKey(PREFERENCE_LAST_BACKUP_DATE)
        private val PREFERENCE_CLIENT_UID_KEY = stringPreferencesKey(PREFERENCE_CLIENT_UID)
        private val PREFERENCE_LOCAL_CURRENCY_KEY = stringPreferencesKey(PREFERENCE_LOCAL_CURRENCY)
    }
}
