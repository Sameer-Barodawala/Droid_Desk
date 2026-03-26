// Top-level build file
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("com.android.library") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
    id("com.google.devtools.ksp") version "1.9.20-1.0.14" apply false
    id("com.google.gms.google-services") version "4.4.0" apply false  // ✅ Changed version
    id("com.google.firebase.crashlytics") version "2.9.9" apply false  // ✅ Changed version
}

// ✅ FIXED: Use layout{} for Gradle 8.x
allprojects {
    repositories {
        // Repositories are now in settings.gradle.kts
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)  // ✅ FIXED: Use layout.buildDirectory
}