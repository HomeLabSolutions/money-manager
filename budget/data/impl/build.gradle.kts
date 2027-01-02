plugins {
    id("moneymanager.domain")
    id("moneymanager.di")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":budget:data:contract"))
            implementation(project(":budget:domain:contract"))
            implementation(project(":budget:domain:model"))
            implementation(project(":core:common"))
            implementation(project(":core:database"))
            implementation(project(":core:datastore"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
        }
    }
}
