plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":user-info:domain:contract"))
    commonMainImplementation(project(":user-info:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
