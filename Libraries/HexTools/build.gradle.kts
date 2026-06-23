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
    explicitApi()

    js {
        nodejs {}
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation(npm(rootProject.file("HexToolsJs/packages/@hextools/renderer")))
            api(libs.kendec)
            api(libs.kotlinUnion)
            api(kotlinWrappers.js)
        }
    }
}
