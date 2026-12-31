package com.d9tilov.android.datastore

import com.d9tilov.android.core.constants.DataConstants.UNKNOWN_BACKUP_DATE
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PreferencesStoreTest {
    @Test
    fun `stores and clears uid local currency backup timestamp and insights consent`() =
        runTest {
            val dataStoreScope = TestScope(UnconfinedTestDispatcher(testScheduler))
            val tempDir = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "mm_datastore_test_${Random.nextLong()}"
            FileSystem.SYSTEM.createDirectories(tempDir)
            val filePath = (tempDir / DATA_STORE_FILE_NAME).toString()
            try {
                val store =
                    PreferencesStore(
                        createPreferencesDataStore(scope = dataStoreScope) { filePath },
                    )

                assertNull(store.uid.first())
                assertNull(store.getLocalCurrency().first())
                assertEquals(UNKNOWN_BACKUP_DATE, store.backupData.first())

                store.updateUid("user-1")
                assertEquals("user-1", store.uid.first())
                assertFalse(store.insightsConsentGranted.first())

                store.grantInsightsConsent()
                assertTrue(store.insightsConsentGranted.first())

                store.updateUid("user-2")
                assertFalse(store.insightsConsentGranted.first())

                store.updateLocalCurrency("EUR")
                assertEquals("EUR", store.getLocalCurrency().first())
                store.resetLocalCurrency()
                assertNull(store.getLocalCurrency().first())

                store.updateLastBackupDate(123456L)
                assertEquals(123456L, store.backupData.first())

                store.clearAllData()
                assertNull(store.uid.first())
                assertEquals(UNKNOWN_BACKUP_DATE, store.backupData.first())
            } finally {
                dataStoreScope.cancel()
                FileSystem.SYSTEM.deleteRecursively(tempDir.toString().toPath())
            }
        }
}
