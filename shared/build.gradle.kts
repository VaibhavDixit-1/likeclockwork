import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("app.cash.sqldelight").version("2.4.0")
}

kotlin {
    android {
        namespace = "com.likeclockwork.shared"
        compileSdk = 37
        minSdk = 31

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_25)
        }

        withHostTest {}
    }

    sourceSets {

        val sqldelight_version = "2.4.0"

        commonMain.dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
                implementation("app.cash.sqldelight:primitive-adapters:$sqldelight_version")
                implementation("app.cash.sqldelight:coroutines-extensions:$sqldelight_version")
            }
      

            androidMain.dependencies {
                implementation("app.cash.sqldelight:android-driver:$sqldelight_version")
            }

    }
}

sqldelight {
    databases {
        create("likeclockworkDB") {
            packageName.set("com.likeclockwork.appdbsq")
        }
    }
}
