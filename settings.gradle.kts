pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
            credentials {
                username = "mapbox" // Obligatoire pour Mapbox
                password = "pk.eyJ1IjoiYWxjeW9uZWUiLCJhIjoiY200bzh5bXF6MGQ0eTJrcjJ6anVlZ3I3cSJ9.DO5i9eAsvAkBotg4KTbJjw" // Votre token de téléchargement Mapbox
            }
        }
    }
}

rootProject.name = "HELMEF"
include(":app")
 