package com.d9tilov.moneymanager.account

import com.d9tilov.android.backup.domain.contract.BackupInteractor
import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.category.domain.contract.CategoryInteractor
import com.d9tilov.android.core.constants.DataConstants.TAG
import com.d9tilov.android.core.model.ResultOf
import com.d9tilov.android.user.domain.contract.UserInteractor
import com.d9tilov.android.user.domain.model.UserProfile
import com.google.firebase.storage.StorageException
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber

@Inject
class PrepareAccountInteractor(
    private val userInteractor: Lazy<UserInteractor>,
    private val backupInteractor: Lazy<BackupInteractor>,
    private val categoryInteractor: Lazy<CategoryInteractor>,
    private val budgetInteractor: Lazy<BudgetInteractor>,
) {
    suspend fun prepare(
        uid: String,
        newUserProfile: () -> UserProfile,
    ): Boolean {
        if (userInteractor.value.getCurrentUser().firstOrNull() == null) {
            when (val result = backupInteractor.value.restoreBackup()) {
                is ResultOf.Success -> {
                    Timber.tag(TAG).d("Database restored successfully")
                    val user = userInteractor.value.getCurrentUser().firstOrNull()
                    if (user?.showPrepopulate == true) {
                        categoryInteractor.value.createDefaultCategories()
                    }
                }

                is ResultOf.Failure -> {
                    val error = result.throwable
                    if (error !is StorageException || error.errorCode != StorageException.ERROR_OBJECT_NOT_FOUND) {
                        Timber.tag(TAG).e(error, "Unable to restore backup during sign-in")
                        return false
                    }
                    userInteractor.value.createUser(newUserProfile())
                    categoryInteractor.value.createDefaultCategories()
                }

                else -> {
                    return false
                }
            }
        }
        budgetInteractor.value.createIfNeeded(uid)
        return true
    }
}
