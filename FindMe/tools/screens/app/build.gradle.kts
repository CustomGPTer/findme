// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
plugins { id("com.android.application") }
val SRC = rootDir.resolve("../../app/src/main").canonicalPath
android {
    namespace = "com.jonjackson.findme"
    compileSdk = 36
    defaultConfig { applicationId = "com.jonjackson.findme"; minSdk = 29; targetSdk = 36; versionCode = 101; versionName = "1.0.1" }
    sourceSets["main"].java.srcDirs(SRC + "/java")
    sourceSets["main"].res.srcDirs(SRC + "/res")
    sourceSets["main"].manifest.srcFile("src/main/AndroidManifest.xml")
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    testOptions { unitTests { isIncludeAndroidResources = true; all { it.systemProperty("robolectric.pixelCopyRenderMode", "hardware"); it.maxHeapSize = "3g" } } }
    lint { abortOnError = false; checkReleaseBuilds = false }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.test:core:1.6.1")
}
