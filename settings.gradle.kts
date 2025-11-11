pluginManagement {
    repositories {
        // Se eliminan los filtros para que Gradle pueda buscar en todos los repositorios
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AppIMDB"
include(":app")
