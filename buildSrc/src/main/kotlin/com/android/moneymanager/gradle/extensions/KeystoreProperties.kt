package com.android.moneymanager.gradle.extensions

import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.io.StringReader
import java.util.Properties

fun Project.keystoreProperty(name: String): Provider<String> =
    providers
        .fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
        .asText
        .map { content ->
            Properties().apply { load(StringReader(content)) }.getProperty(name).orEmpty()
        }.orElse("")
