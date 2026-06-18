@file:OptIn(ExperimentalDistributionDsl::class)

import org.jetbrains.kotlin.gradle.targets.js.dsl.ExperimentalDistributionDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.google.ksp)
}


repositories {
    mavenCentral()

    maven("https://maven.trans.fish/releases/")
}


group = "io.github.master_bw3"
version = "1.0-SNAPSHOT"

kotlin {
    js {
        browser {
        }
        useEsModules()
        binaries.executable()
    }

    sourceSets {
        all {
            languageSettings {
                optIn("kotlin.js.ExperimentalJsExport")
            }
        }

        jsMain {
            dependencies {
                implementation(project(":Libraries:HexTools"))
                implementation(libs.kendec)
                implementation(libs.kotlinx.browser)
                implementation(libs.kotlinx.html)
                implementation(kotlinWrappers.css)
//                implementation(kotlinWrappers.web)
//                implementation(kotlinWrappers.browser)

            }
        }

    }
}

val hexGridDist: Configuration by configurations.creating {
    isCanBeResolved = false
}

artifacts {
    add(hexGridDist.name, tasks.named("jsBrowserDistribution").map { it.outputs.files.single() })
}
