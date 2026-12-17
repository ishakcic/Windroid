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
        // topjohnwu/libsu JitPack uzerinden yayinlanir
        maven("https://jitpack.io")
    }
}

rootProject.name = "Windroid"
include(
    ":app",
    ":core-ui",
    ":core-data",
    ":core-root",
    ":feature-launcher",
    ":feature-settings",
    ":feature-files",
    ":feature-dialer",
    ":feature-messaging",
    ":feature-wifi",
    ":feature-hotspot",
)
