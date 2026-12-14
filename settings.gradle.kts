pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FitNotesBetter"
include(":core")
// The Android app needs the Android SDK and Google's Maven repo. It is only included when asked,
// so `gradle :core:test` works on machines without the SDK: gradle -PincludeApp :app:assembleDebug
if (providers.gradleProperty("includeApp").isPresent) {
    include(":app")
}
