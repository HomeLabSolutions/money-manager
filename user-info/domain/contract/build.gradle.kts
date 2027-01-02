plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":user-info:domain:model"))

    commonMainImplementation(libs.kotlinx.coroutines.core)
}
