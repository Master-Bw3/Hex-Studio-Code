plugins {
    alias(libs.plugins.kotlinMultiplatform)
}


repositories {
    mavenCentral()
}

kotlin {
    js {
        nodejs {}
    }

    sourceSets {
        jsMain.dependencies {
            implementation(npm("@types/vscode", libs.versions.vscode.get())) // used by `generateExternals` task
        }
    }
}

