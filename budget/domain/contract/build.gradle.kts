plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":budget:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
}
