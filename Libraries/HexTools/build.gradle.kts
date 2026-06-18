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
            implementation(npm("react", libs.versions.react.get()))
            implementation(npm("react-dom", libs.versions.react.get()))
            implementation(npm("@mantine/core", libs.versions.mantine.get()))
            implementation(npm("@mantine/hooks", libs.versions.mantine.get()))
            implementation(npm(rootProject.file("HexToolsJs/packages/@hextools/renderer")))
            implementation(npm(rootProject.file("HexToolsJs/packages/@hextools/react")))
            api(libs.kendec)
            api(libs.kotlinUnion)
        }
    }
}
