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
}

compose.desktop {
    application {
        mainClass = "studio.csd.todo.TodoAppKt"
    }
}

tasks.register<JavaExec>("runDocumentPreview") {
    group = "application"
    description = "Run the original CSD document preview"
    mainClass.set("studio.csd.MainKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runBezierEditor") {
    group = "application"
    description = "Run the interactive Bezier curve editor"
    mainClass.set("studio.csd.bezier.BezierEditorKt")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<JavaExec>("runTodo") {
    group = "application"
    mainClass.set("studio.csd.todo.TodoAppKt")
    classpath = sourceSets["main"].runtimeClasspath
}
