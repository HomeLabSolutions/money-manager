import com.android.moneymanager.gradle.extensions.configureKmpAndroid

plugins {
    id("moneymanager.domain")
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("com.android.lint")
    id("moneymanager.di")
}

kotlin {
    configureKmpAndroid(
        target = android,
        namespace = "com.d9tilov.android.transaction.regular.impl",
        enableAndroidResources = true,
    )
}

dependencies {
    androidMainImplementation(project(":core:common-android"))
    androidMainImplementation(project(":notification"))
    androidMainImplementation(project(":notification:domain"))
    androidMainImplementation(project(":transaction:domain:contract"))
    androidMainImplementation(libs.androidx.work.runtime)
    androidMainImplementation(libs.kermit)

    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":core:database"))
    commonMainImplementation(project(":core:datastore"))
    commonMainImplementation(project(":transaction:regular:data:contract"))
    commonMainImplementation(project(":transaction:regular:domain:contract"))
    commonMainImplementation(project(":transaction:regular:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)
}
