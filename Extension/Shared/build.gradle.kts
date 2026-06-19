@file:OptIn(ExperimentalDistributionDsl::class)

import org.jetbrains.kotlin.gradle.targets.js.dsl.ExperimentalDistributionDsl
import org.jetbrains.kotlin.gradle.targets.js.ir.DefaultIncrementalSyncTask
import org.jetbrains.kotlin.gradle.targets.js.npm.fromSrcPackageJson
import org.jetbrains.kotlin.gradle.targets.js.npm.npmProject
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

group = "io.github.master_bw3"
version = "1.0-SNAPSHOT"


repositories {
    mavenCentral()

    maven("https://maven.trans.fish/releases/")
}


kotlin {
    js {
        browser {}
        binaries.executable()
    }

    sourceSets {
        all {
            languageSettings {
                optIn("kotlin.js.ExperimentalJsExport")
            }
        }
        jsMain.dependencies {
            implementation(project(":Libraries:HexTools"))
            implementation(libs.kendec)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.okio)
        }
    }
}
