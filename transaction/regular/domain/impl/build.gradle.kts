plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":category:domain:contract"))
    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(project(":transaction:regular:domain:contract"))
    commonMainImplementation(project(":transaction:regular:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
