plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":widget:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
}
