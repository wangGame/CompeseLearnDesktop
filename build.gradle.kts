plugins {
    kotlin("jvm") version "2.1.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
    id("org.jetbrains.compose") version "1.8.2"
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material)
    implementation("androidx.lifecycle:lifecycle-viewmodel-desktop:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.7.3")
}

compose.desktop {
    application {
        mainClass = "studio.csd.workbench.WorkbenchLauncherKt"
    }
}

tasks.register<JavaExec>("runDocumentPreview") {
    group = "application"
    description = "Run the original CSD document preview"
    mainClass.set("studio.csd.MainKt")
    classpath = sourceSets["main"].runtimeClasspath
}
