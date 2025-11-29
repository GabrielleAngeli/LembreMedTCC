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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "LembreMed"
include(":app")
include(":features")
include(":core")
include(":features:home")
include(":features:login")
include(":features:medicationFrequency")
include(":features:welcome")
include(":features:assistedRegistration")
include(":features:assistedDetails")
include(":features:medicationSearch")
include(":features:medicationCompartment")
include(":features:medicationStockReminder")
include(":features:medicationDetails")
include(":features:settings")
include(":features:assistedhome")
include(":features:progress")
include(":features:assistedProgressDetails")
include(":features:assistedTreatment")
include(":features:dispenserConfig")
include(":features:profile")
