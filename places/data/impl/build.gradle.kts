import com.android.moneymanager.gradle.extensions.keystoreProperty

plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
    alias(libs.plugins.buildconfig)
}

buildConfig {
    packageName("com.d9tilov.android.places.data.impl")
    buildConfigField("GEOAPIFY_API_KEY", keystoreProperty("geoapify_api_key"))
}

dependencies {
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":places:data:contract"))
    commonMainImplementation(project(":places:domain:contract"))
    commonMainImplementation(project(":places:domain:model"))
    commonMainImplementation(libs.ktor.client.core)
    commonMainImplementation(libs.ktor.http)

    commonTestImplementation(project(":core:network"))
    commonTestImplementation(kotlin("test"))
    commonTestImplementation(libs.kotlinx.coroutines.test)
    commonTestImplementation(libs.kotlinx.serialization.json)
    commonTestImplementation(libs.ktor.client.mock)
}
