@file:OptIn(ExperimentalDistributionDsl::class)

import org.jetbrains.kotlin.gradle.targets.js.dsl.ExperimentalDistributionDsl
import org.jetbrains.kotlin.gradle.targets.js.ir.DefaultIncrementalSyncTask

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlin.serialization)
}

group = "io.github.master_bw3"
version = "1.0-SNAPSHOT"


repositories {
    mavenCentral()
    maven("https://maven.trans.fish/releases/")
    maven("https://central.sonatype.com/repository/maven-snapshots")
}


kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }

    js {
        browser {
            testTask {
                useMocha {}
            }
        }
        binaries.executable()


        compilations["main"].packageJson {
            name = "hexStudioCode-extension"
            customField("displayName" to "Hex Studio Code")
            customField("description" to "My first extension")
            customField("publisher" to "todo-change-this")

            customField("categories" to listOf("Other"))
            customField(
                "activationEvents" to emptyList<String>()
            )
            customField(
                "contributes" to mapOf(
                    "commands" to listOf(
                        mapOf(
                            "command" to "hexStudioCode.sortPatterns",
                            "title" to "Sort Patterns",
                            "enablement" to "activeCustomEditorId == 'hexStudioCode.hexGrid'"
                        ),
                        mapOf(
                            "command" to "hexStudioCode.hexGrid.new",
                            "title" to "Open New Hex Grid"
                        )
                    ),
                    "keybindings" to listOf(
                        mapOf(
                            "command" to "hexStudioCode.sortPatterns",
                            "key" to "ctrl+alt+l",
                            "when" to "activeCustomEditorId == 'hexStudioCode.hexGrid'"
                        )
                    ),
                    "customEditors" to listOf(
                        mapOf(
                            "viewType" to "hexStudioCode.hexGrid",
                            "displayName" to "Hex Grid",
                            "selector" to listOf(
                                mapOf("filenamePattern" to "*.hexpattern"),
                                mapOf("filenamePattern" to "*.hexcasting"),
                                mapOf("filenamePattern" to "*.hexagon")
                            ),
                            "priority" to "option"
                        )
                    ),
                    "menus" to mapOf(
                        "webview/context" to listOf(
                            mapOf(
                                "command" to "hexStudioCode.sortPatterns",
                                "when" to "activeCustomEditorId == 'hexStudioCode.hexGrid'"
                            )
                        )
                    ),
                    "views" to mapOf(
                        "explorer" to listOf(
                            mapOf(
                                "id" to "patterns",
                                "name" to "Patterns",
                                "when" to "activeCustomEditorId == 'hexStudioCode.hexGrid'"
                            )
                        )
                    ),
                )
            )
            customField("engines" to mapOf("vscode" to "^${libs.versions.vscode.get()}"))
        }

        compilations["test"].packageJson {
            customField(
                "mocha",
                mapOf(
                    "require" to listOf(
                        "kotlin/test-setup.js"
                    )
                )
            )
        }
    }

    sourceSets {
        all {
            languageSettings {
                optIn("kotlin.js.ExperimentalJsExport")
            }
        }
        jsMain.dependencies {
            implementation(project(":Extension:Shared"))

            implementation(project(":Libraries:VSCode"))
            implementation(project(":Libraries:HexTools"))
            implementation(project(":Libraries:HexxyApi"))
            implementation(libs.kotlinx.html)
            implementation(libs.kendec)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.okio)
            implementation(libs.betterParse)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kompress)
            implementation(kotlinWrappers.js)
            implementation(libs.svg4kt)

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