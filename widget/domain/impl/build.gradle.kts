plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":billing:domain:contract"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(project(":transaction:domain:contract"))
    commonMainImplementation(project(":transaction:domain:model"))
    commonMainImplementation(project(":user-info:domain:contract"))
    commonMainImplementation(project(":user-info:domain:model"))
    commonMainImplementation(project(":widget:domain:contract"))
    commonMainImplementation(project(":widget:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)

    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
