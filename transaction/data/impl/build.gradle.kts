plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

dependencies {
    commonMainImplementation(project(":category:domain:model"))
    commonMainImplementation(project(":core:common"))
    commonMainImplementation(project(":core:database"))
    commonMainImplementation(project(":core:datastore"))
    commonMainImplementation(project(":places:domain:model"))
    commonMainImplementation(project(":transaction:data:contract"))
    commonMainImplementation(project(":transaction:domain:contract"))
    commonMainImplementation(project(":transaction:domain:model"))
    commonMainImplementation(project(":widget:domain:contract"))
    commonMainImplementation(libs.kotlinx.coroutines.core)
    commonMainImplementation(libs.kotlinx.datetime)
    commonMainImplementation(libs.paging.common)

    commonTestImplementation(kotlin("test"))
    commonTestImplementation(libs.datastore.core)
    commonTestImplementation(libs.datastore.preferences.core)
    commonTestImplementation(libs.kotlinx.coroutines.test)
    commonTestImplementation(libs.room.runtime)
}
