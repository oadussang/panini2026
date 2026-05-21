pluginManagement {
    repositories {
        gradlePluginPortal()
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

rootProject.name = "panini2026"

include(":composeApp")

// core
include(":core:common")
include(":core:designsystem")
include(":core:di")
include(":core:platform")

// data
include(":data:firebase")

// feature: catalog
include(":feature:catalog:api")
include(":feature:catalog:domain")
include(":feature:catalog:data")
include(":feature:catalog:presentation")
include(":feature:catalog:di")

// feature: auth
include(":feature:auth:api")
include(":feature:auth:domain")
include(":feature:auth:data")
include(":feature:auth:presentation")
include(":feature:auth:di")

// feature: album
include(":feature:album:api")
include(":feature:album:domain")
include(":feature:album:data")
include(":feature:album:presentation")
include(":feature:album:di")

// feature: duplicates
include(":feature:duplicates:api")
include(":feature:duplicates:domain")
include(":feature:duplicates:data")
include(":feature:duplicates:presentation")
include(":feature:duplicates:di")

// feature: friends
include(":feature:friends:api")
include(":feature:friends:domain")
include(":feature:friends:data")
include(":feature:friends:presentation")
include(":feature:friends:di")

// feature: compare
include(":feature:compare:api")
include(":feature:compare:domain")
include(":feature:compare:data")
include(":feature:compare:presentation")
include(":feature:compare:di")
