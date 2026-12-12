plugins {
    id("moneymanager.domain")
}

dependencies {
    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":currency:domain:model"))
    commonMainImplementation(project(":places:domain:model"))
    commonMainImplementation(libs.kotlinx.datetime)
}
