plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "webApp.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

tasks.withType<Copy>().configureEach {
    if (name.contains("ProcessResources", ignoreCase = true) ||
        name.contains("ExecutableCompileSync", ignoreCase = true)
    ) {
        val envFile = project.rootProject.file(".env")
        val tokens = mutableMapOf<String, String>()
        if (envFile.exists()) {
            envFile.readLines().forEach { line ->
                val trimmed = line.trim()
                if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && trimmed.contains("=")) {
                    val idx = trimmed.indexOf("=")
                    val key = trimmed.substring(0, idx).trim()
                    val value = trimmed.substring(idx + 1).trim().removeSurrounding("\"")
                    tokens["__${key}__"] = value
                }
            }
        }
        listOf(
            "FIREBASE_API_KEY",
            "FIREBASE_AUTH_DOMAIN",
            "FIREBASE_PROJECT_ID",
            "FIREBASE_STORAGE_BUCKET",
            "FIREBASE_MESSAGING_SENDER_ID",
            "FIREBASE_APP_ID"
        ).forEach { key ->
            val placeholder = "__${key}__"
            if (!tokens.containsKey(placeholder)) {
                val envVal = System.getenv(key)
                if (!envVal.isNullOrEmpty()) tokens[placeholder] = envVal
            }
        }
        if (tokens.isNotEmpty()) {
            filesMatching("index.html") {
                filter { line ->
                    var result = line
                    tokens.forEach { (k, v) ->
                        if (result.contains(k)) result = result.replace(k, v)
                    }
                    result
                }
            }
        }
    }
}
