plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":billing:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
}
