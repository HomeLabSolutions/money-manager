package com.d9tilov.android.core.di

import com.d9tilov.android.core.locale.LocaleProvider
import com.d9tilov.android.core.locale.LocaleProviderImpl
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo

@BindingContainer
@ContributesTo(AppScope::class)
interface LocaleModule {
    @Binds
    val LocaleProviderImpl.provideLocaleProvider: LocaleProvider
}
