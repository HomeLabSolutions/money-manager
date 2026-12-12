plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":backup:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
}
