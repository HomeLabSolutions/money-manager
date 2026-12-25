plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(project(":places:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
