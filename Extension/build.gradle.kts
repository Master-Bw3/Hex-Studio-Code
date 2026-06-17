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
        nodejs {}
        binaries.executable()

        compilations["main"].packageJson {
                customField("categories", listOf("Other"))
                customField("activationEvents", listOf("onCommand:helloworld.helloWorld"))
                customField("contributes", mapOf("commands" to listOf(mapOf("command" to "helloworld.helloWorld", "title" to "Hello World"))))
                customField("engines", mapOf("vscode" to "^1.60.0"))
                customField("displayName", "HelloWorld")
                customField("description", "My first extension")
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