plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.jsPlainObjects)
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
            implementation(npm("@types/vscode", libs.versions.vscode.get())) // used by `generateExternals` task
        }
    }
}

