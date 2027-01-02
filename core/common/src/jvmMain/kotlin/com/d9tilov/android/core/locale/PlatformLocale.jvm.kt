package com.d9tilov.android.core.locale

import java.util.Locale

internal actual fun platformLanguageCode(): String = Locale.getDefault().language
