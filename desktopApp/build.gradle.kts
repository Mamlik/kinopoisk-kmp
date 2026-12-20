import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.coroutines.swing)

    implementation(libs.compose.ui)
    implementation(libs.compose.runtime)
}

compose.desktop {
    application {
        mainClass = "app.kadr.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "app.kadr"
            packageVersion = "1.0.0"
        }
    }
}