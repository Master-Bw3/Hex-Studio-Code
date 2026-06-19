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

        compilations["main"].packageJson {
            name = "hex-studio-code"
            customField("displayName" to "Hex Studio Code")
            customField("description" to "My first extension")

            customField("categories" to listOf("Other"))
            customField(
                "activationEvents" to emptyList<String>()
            )
            customField(
                "contributes" to mapOf(
                    "commands" to listOf(
                        mapOf(
                            "command" to "hex-studio-code.helloWorld",
                            "title" to "Hello World"
                        )
                    ),
                    "customEditors" to listOf(
                        mapOf(
                            "viewType" to "hex-studio-code.hexcasting",
                            "displayName" to "Hex Grid",
                            "selector" to listOf(
                                mapOf("filenamePattern" to "*.hexcasting"),
                                mapOf("filenamePattern" to "*.hexagon")
                            ),
                            "priority" to "option"
                        )
                    ),
                    "views" to mapOf(
                        "explorer" to listOf(
                            mapOf(
                                "id" to "patterns",
                                "name" to "Patterns"
                            )
                        )
                    )
                )
            )
            customField("engines" to mapOf("vscode" to "^${libs.versions.vscode.get()}"))
        }
    }

    sourceSets {
        all {
            languageSettings {
                optIn("kotlin.js.ExperimentalJsExport")
            }
        }
        jsMain.dependencies {
            implementation(project(":Libraries:VSCode"))
            implementation(project(":Libraries:HexTools"))
            implementation(libs.kendec)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.okio)
            implementation(project(":Extension:Shared"))

            implementation(devNpm("generate-package-json-webpack-plugin", "2.7.0"))
        }
    }
}

val hexGridDist: Configuration by configurations.creating {
    isCanBeConsumed = false
}

dependencies {
    hexGridDist(project(":Extension:HexGrid", "hexGridDist"))
}

tasks.register<Copy>("processHexGridResources") {
    dependsOn(":Extension:HexGrid:jsBrowserDistribution")
    from(hexGridDist)
    into(layout.buildDirectory.dir("processedResources/js/main"))
}

tasks.named<ProcessResources>("jsProcessResources") {
    dependsOn("processHexGridResources")
}

//tasks.register("installExtension", Sync::class) {
//    dependsOn("productionExecutableCompileSync")
//    from({
//        kotlin.js().compilations.named("main").map { it.npmProject.dir }
//    })
//    into {
//        project.provider { File(providers.systemProperty("user.home").get()).resolve(".vscode/extensions").resolve(project.name) }
//    }
//    doFirst {
//        logger.info("Installing VS Code extension into $destinationDir")
//    }
//}



tasks.register<Exec>("debugExtension") {
    dependsOn("jsDevelopmentExecutableCompileSync")
    val executableTask =
        tasks.named<DefaultIncrementalSyncTask>("jsDevelopmentExecutableCompileSync")
    val outputDir = executableTask.flatMap { it.destinationDirectory }

    doFirst {
        val extensionDir = outputDir.get().parent
        println("dir $extensionDir")
        commandLine(
            "code", "--inspect-extensions=9229", "--extensionDevelopmentPath=$extensionDir"
        )
    }
}