plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":transaction:domain:model"))
    commonMainImplementation(project(":transaction:regular:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)
    commonMainImplementation(libs.paging.common)
}
