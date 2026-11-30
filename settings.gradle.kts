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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MovieRx"
include(":app")
 
include(":core:common")
include(":core:presentation")
include(":core:designsystem")
include(":core:network")
include(":core:datastore")
include(":core:database")

include(":domain:system")
include(":domain:provider")
include(":domain:movie")

include(":data:system")
include(":data:provider")
include(":data:movie")

include(":feature:splash")
include(":feature:ottselect")
include(":feature:receipt")
include(":feature:detail")
include(":feature:bookmark")
include(":feature:setting")
include(":feature:explore")
include(":feature:search")
