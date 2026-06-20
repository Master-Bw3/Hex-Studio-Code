plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.resources)
}

group = "org.example"
version = "1.0-SNAPSHOT"


repositories {
    mavenCentral()

    maven("https://maven.trans.fish/releases/")
}


kotlin {
    js {
        nodejs {}
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation(npm(rootProject.file("HexToolsJs/packages/@hextools/renderer")))
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.bundles.ktor.client)
        }

        jsTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.resources)
        }
    }
}
