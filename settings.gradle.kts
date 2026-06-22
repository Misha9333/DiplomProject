@file:Suppress("UnstableApiUsage")
pluginManagement {
    repositories {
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

rootProject.name = "DiplomChess"

include(":app")
include(":core:chess")
include(":core:database")
include(":core:datastore")
include(":core:stockfish")
include(":feature:game")
include(":feature:home")
include(":feature:profile")
include(":feature:training")

