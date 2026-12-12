plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(libs.kotlinx.datetime)
}
