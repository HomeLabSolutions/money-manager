package com.d9tilov.android.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun createIosPreferencesStore(): PreferencesStore = PreferencesStore(createIosDataStore())

@OptIn(ExperimentalForeignApi::class)
internal fun createIosDataStore(): DataStore<Preferences> =
    createPreferencesDataStore {
        val documentDirectory =
            NSFileManager.defaultManager.URLForDirectory(
                directory = NSDocumentDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = null,
            )
        "${requireNotNull(documentDirectory?.path)}/$DATA_STORE_FILE_NAME"
    }
