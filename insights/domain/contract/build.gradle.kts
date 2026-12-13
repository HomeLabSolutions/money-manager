plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":insights:domain:model"))
    commonMainImplementation(project(":user-info:domain:model"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)
}
