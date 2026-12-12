plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":budget:domain:contract"))
    commonMainImplementation(project(":budget:domain:model"))
    commonMainImplementation(project(":category:domain:contract"))
    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":currency:domain:contract"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(project(":places:domain:model"))
    commonMainImplementation(project(":transaction:domain:contract"))
    commonMainImplementation(project(":transaction:domain:model"))
    commonMainImplementation(project(":transaction:regular:domain:contract"))
    commonMainImplementation(project(":transaction:regular:domain:model"))
    commonMainImplementation(project(":user-info:domain:contract"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)
    commonMainImplementation(libs.paging.common)

    commonTestImplementation(libs.kotlin.test)

    jvmTestImplementation(project(":currency:domain:impl"))
    jvmTestImplementation(libs.junit)
    jvmTestImplementation(libs.kotlinx.coroutines.test)
    jvmTestImplementation(libs.mockk.core)
}
