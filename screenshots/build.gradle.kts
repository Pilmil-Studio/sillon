import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Module de captures JVM (non embarqué dans l'appli) via Paparazzi.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("app.cash.paparazzi")
}

android {
    namespace = "fr.pilmil.sillon.screenshots"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":shared"))
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.9.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.compose.components:components-resources:1.7.3")
}

tasks.withType<Test>().configureEach {
    // Une JVM par classe : les ressources localisées sont mises en cache au premier accès.
    forkEvery = 1
    testLogging {
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        events("failed")
    }
}
