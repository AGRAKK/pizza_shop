// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.8.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // Плагин kotlin("kapt") отдельно здесь НЕ УКАЗЫВАЕТСЯ, он идет в составе "org.jetbrains.kotlin.android"
 //   id("com.google.gms.google-services") version "4.4.2" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}