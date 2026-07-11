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

rootProject.name = "AndroidHermesAgent"
include(":app")
include(":core:core-model")
include(":core:core-policy")
include(":core:core-agent")
include(":platform-android:storage")
include(":platform-android:notifications")
include(":platform-android:endpoint")
include(":platform-android:speech")
include(":testing")
