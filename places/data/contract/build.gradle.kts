plugins {
    id("moneymanager.domain")
    alias(libs.plugins.serialization)
}

dependencies {
    commonMainImplementation(project(":places:domain:model"))
    commonMainImplementation(libs.kotlinx.serialization.core)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.serialization.json)
}
