package com.d9tilov.android.common.android.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import co.touchlab.kermit.Logger
import com.d9tilov.android.core.constants.DataConstants.TAG

fun getAppVersion(context: Context): String {
    return try {
        val packageInfo =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
        val a = packageInfo.versionName ?: "N/A"
        Logger.withTag(TAG).d { "Version: $a" }
        a
    } catch (e: UnsupportedOperationException) {
        Logger.withTag(TAG).e { "Can't get app version. Unsupported operation: $e" }
        "N/A"
    } catch (e: PackageManager.NameNotFoundException) {
        Logger.withTag(TAG).e { "Can't get app version. Name not found: $e" }
        "N/A"
    }
}
