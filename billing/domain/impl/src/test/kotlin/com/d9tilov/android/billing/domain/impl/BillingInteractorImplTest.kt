package com.d9tilov.android.billing.domain.impl

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingInteractorImplTest {
    @Test
    fun `isPremium always emits true`() =
        runTest {
            val interactor = BillingInteractorImpl()

            assertTrue(interactor.isPremium().first())
        }
}
