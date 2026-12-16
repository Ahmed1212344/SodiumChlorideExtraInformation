rootProject.name = "sodiumchloridextrainformation"

pluginManagement {
    repositories {
        maven { url = uri("https://maven.fabricmc.net/") }
        maven { url = uri("https://maven.neoforged.net/releases/") }
        gradlePluginPortal()
    }
    dependencyResolutionManagement {
        repositories {
            mavenCentral()
            maven("https://parchmentmc.org")
            maven("https://caffeinemc.net")
            maven("https://caffeinemc.net")
            maven("https://modrinth.com")
            maven("https://minecraft.net")
            maven("https://jitpack.io") {
                content { includeGroup("com.github.SrRapero720") }
            }
        }
    }
}

include("common")
include("fabric")
include("neoforge")