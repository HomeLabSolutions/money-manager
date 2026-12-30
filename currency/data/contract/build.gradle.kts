plugins {
    id("moneymanager.domain")
    alias(libs.plugins.serialization)
}

dependencies {
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.serialization.core)
    commonMainImplementation(libs.kotlinx.serialization.json)
}
