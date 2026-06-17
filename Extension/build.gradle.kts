@file:OptIn(ExperimentalDistributionDsl::class)

import org.jetbrains.kotlin.gradle.targets.js.dsl.ExperimentalDistributionDsl
import org.jetbrains.kotlin.gradle.targets.js.npm.fromSrcPackageJson
import org.jetbrains.kotlin.gradle.targets.js.npm.npmProject

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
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
            implementation(project(":Libraries"))
//            implementation(npm(rootProject.file("HexToolsJs/packages/@hextools/react/dist")))
            implementation(npm(rootProject.file("HexToolsJs/packages/@hextools/renderer")))
            implementation(devNpm("generate-package-json-webpack-plugin", "2.7.0"))
        }
    }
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

tasks.register("processResources") {

}

tasks.register<Exec>("debugExtension") {
    dependsOn("build")

    val pathProvider = kotlin.js()
        .compilations
        .named("main")
        .flatMap { it.npmProject.dir }

    doFirst {
        val path = pathProvider.get().asFile.absolutePath
        commandLine(
            "code",
            "--inspect-extensions=9229",
            "--extensionDevelopmentPath=$path"
        )
    }
}

tasks.register<Exec>("debugBundledExtension") {
    dependsOn("jsBrowserDevelopmentWebpack")
    val webpackTask =
        tasks.named<org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack>("jsBrowserDevelopmentWebpack")
    val outputDir = webpackTask.flatMap { it.outputDirectory }

    doFirst {
        val path = outputDir.get().asFile.absolutePath
        commandLine(
            "code", "--inspect-extensions=9229", "--extensionDevelopmentPath=$path"
        )
    }
}