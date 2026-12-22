pluginManagement {
    resolutionStrategy {
        eachPlugin {
            when (requested.id.id) {
                "com.android.application" -> {
                    useModule(
                        "com.android.tools.build:gradle:${requested.version}"
                    )
                }

                "com.google.devtools.ksp" -> {
                    useModule(
                        "com.google.devtools.ksp:symbol-processing-gradle-plugin:${requested.version}"
                    )
                }
            }
        }
    }

    repositories {
        google()

        maven {
            url = uri("https://maven.aliyun.com/repository/central")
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

        maven {
            url = uri("https://maven.aliyun.com/repository/central")
        }

        mavenCentral()
    }
}

rootProject.name = "Luna"
include(":app")