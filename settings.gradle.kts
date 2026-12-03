try {
    val pe = Class.forName("java.lang.ProcessEnvironment")
    val field = pe.getDeclaredField("theCaseInsensitiveEnvironment")
    field.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    val map = field.get(null) as MutableMap<String, String>
    map.remove("ANDROID_PREFS_ROOT")
} catch (t: Throwable) {
    try {
        val env = System.getenv()
        val field = env.javaClass.getDeclaredField("m")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val map = field.get(env) as MutableMap<String, String>
        map.remove("ANDROID_PREFS_ROOT")
    } catch (t2: Throwable) {}
}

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

rootProject.name = "Boleias UBI"
include(":app")
 