plugins {
    id("moneymanager.domain")
    alias(libs.plugins.serialization)
}

dependencies {
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(libs.kotlinx.serialization.core)

    commonTestImplementation(libs.kotlin.test)
    commonTestImplementation(libs.kotlinx.serialization.json)
}
