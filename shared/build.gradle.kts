import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    android {
        namespace = "app.kadr.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
        androidResources { enable = true }
    }
    jvm { compilerOptions { jvmTarget = JvmTarget.JVM_17 } }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "Shared"
            isStatic = true
            linkerOpts("-lsqlite3")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(project(":core:ui"))
            implementation(project(":core:db"))
            implementation(project(":core:network"))
            implementation(project(":features:main"))
            implementation(project(":features:favorites"))
            implementation(project(":features:detail"))
            implementation(libs.nav3)
            implementation(libs.viewmodelNav)
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.resources)
            implementation(libs.viewmodel)
        }
        jvmTest.dependencies {
            implementation("org.jetbrains.compose.ui:ui-test-desktop:${libs.versions.compose.get()}")
            implementation(compose.desktop.currentOs)
            implementation(libs.coroutines.swing)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
    }
}

// A missing key selects the local sample catalog. Never commit generated sources.
val keyProvider = providers.gradleProperty("KINOPOISK_API_KEY")
    .orElse(providers.environmentVariable("KINOPOISK_API_KEY"))
    .orElse(providers.fileContents(rootProject.layout.projectDirectory.file("kinopoisk.key")).asText)
    .orElse("")
val configDir = layout.buildDirectory.dir("generated/kadr/commonMain")
val generateApiConfig by tasks.registering {
    inputs.property("apiKey", keyProvider)
    outputs.dir(configDir)
    doLast {
        val key = keyProvider.get().trim()
        require(key.matches(Regex("[A-Za-z0-9._-]*"))) { "Invalid KINOPOISK_API_KEY format" }
        val file = configDir.get().file("app/kadr/ApiConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText("package app.kadr\ninternal const val API_KEY = \"$key\"\n")
    }
}
kotlin.sourceSets.commonMain { kotlin.srcDir(generateApiConfig) }
