pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

val playerRepository = providers.gradleProperty("playerRepository").get()
val playerCatalogVersion = providers.gradleProperty("playerCatalogVersion").get()

dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository { maven { url = uri(playerRepository) } }
            filter { includeGroup("co.juuno") }
        }
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
    versionCatalogs {
        create("libs") { from("co.juuno:player-catalog:$playerCatalogVersion") }
    }
}

rootProject.name = "AndroidPlayerTemplate"
include(":whitelabel-player")
project(":whitelabel-player").buildFileName = "../player/build.gradle.kts"
