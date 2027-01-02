import com.android.moneymanager.gradle.extensions.configureKmpAndroid
import com.android.moneymanager.gradle.extensions.keystoreProperty

plugins {
    id("moneymanager.domain")
    alias(libs.plugins.android.kotlin.multiplatform.library)
    id("com.android.lint")
    id("moneymanager.di")
    alias(libs.plugins.buildconfig)
}

kotlin {
    configureKmpAndroid(
        target = android,
        namespace = "com.d9tilov.android.currency.data.impl",
    )
}

buildConfig {
    packageName("com.d9tilov.android.currency.data.impl")
    buildConfigField("CURRENCY_API_KEY", keystoreProperty("currency_api_key"))
    buildConfigField("GEOCODING_API_KEY", keystoreProperty("geocoding_api_key"))
}

dependencies {
    androidMainImplementation(project(":core:common-android"))
    androidMainImplementation(libs.androidx.work.runtime)
    androidMainImplementation(libs.kermit)

    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":core:database"))
    commonMainImplementation(project(":core:datastore"))
    commonMainImplementation(project(":currency:data:contract"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)
    commonMainImplementation(libs.kotlinx.serialization.json)
    commonMainImplementation(libs.ktor.client.core)
    commonMainImplementation(libs.ktor.http)

    commonTestImplementation(project(":core:network"))
    commonTestImplementation(kotlin("test"))
    commonTestImplementation(libs.kotlinx.coroutines.test)
    commonTestImplementation(libs.ktor.client.mock)
}
