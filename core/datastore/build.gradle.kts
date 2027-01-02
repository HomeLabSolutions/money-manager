plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(libs.datastore.core)
    commonMainImplementation(libs.datastore.preferences.core)
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.okio)

    commonTestImplementation(kotlin("test"))
    commonTestImplementation(libs.kotlinx.coroutines.test)
}
