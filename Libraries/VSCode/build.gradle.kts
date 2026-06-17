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
    }

    sourceSets {
        jsMain.dependencies {
            implementation(npm("@types/vscode", libs.versions.vscode.get())) // used by `generateExternals` task
        }
    }
}

