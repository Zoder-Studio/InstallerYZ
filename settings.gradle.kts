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

rootProject.name = "InstallerYZ"

include(":app")

// Core modules
include(":core:common")
include(":core:models")
include(":core:domain")
include(":core:database")
include(":core:datastore")
include(":core:network")
include(":core:security")
include(":core:yara")

// Feature modules
include(":feature:home")
include(":feature:installation")
include(":feature:appmanager")
include(":feature:downloads")
include(":feature:updates")
include(":feature:backup")
include(":feature:repositories")
include(":feature:securitycenter")
include(":feature:settings")

// Installer modules
include(":installer:engine")
include(":installer:provider:api")
include(":installer:provider:manager")
include(":installer:provider:nativeprovider")
include(":installer:provider:adb")
include(":installer:provider:shizuku")
include(":installer:provider:dhizuku")

// Package modules
include(":pkg:resolution")
include(":pkg:downloading")
include(":pkg:storage")
include(":pkg:analysis")
include(":pkg:bundle")
