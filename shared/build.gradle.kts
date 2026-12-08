import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.kotlin.serialization)
}

val localPropsText = providers.fileContents(
    rootProject.layout.projectDirectory.file("local.properties")
).asText.orNull
val localProps = Properties().apply {
    if (!localPropsText.isNullOrBlank()) {
        load(StringReader(localPropsText))
    }
}
val bundledApiId = (
    providers.environmentVariable("TELEBAKSHO_API_ID").orNull
        ?: localProps.getProperty("telegram.apiId")
    )?.trim()?.toIntOrNull() ?: 0
val bundledApiHash = (
    providers.environmentVariable("TELEBAKSHO_API_HASH").orNull
        ?: localProps.getProperty("telegram.apiHash")
    )?.trim().orEmpty()

val generateBundledTelegramConfig = tasks.register("generateBundledTelegramConfig") {
    description = "Generates BundledTelegramConfig.kt from gitignored local.properties or environment variables"
    group = "build"
    val outDir = layout.buildDirectory.dir("generated/telegramconfig")
    val apiIdValue = bundledApiId
    val apiHashValue = bundledApiHash
    inputs.property("apiId", apiIdValue)
    inputs.property("apiHash", apiHashValue)
    outputs.dir(outDir)
    doLast {
        val file = outDir.get()
            .file("com/drdisagree/teledrive/core/telegram/BundledTelegramConfig.kt").asFile
        file.parentFile.mkdirs()
        val escapedHash = apiHashValue.replace("\\", "\\\\").replace("\"", "\\\"")
        file.writeText(
            """
            package com.drdisagree.teledrive.core.telegram

            /**
             * Optional app-level Telegram API credentials injected at build time from gitignored
             * local.properties (telegram.apiId / telegram.apiHash) or env vars so end-users can
             * sign in directly with phone number or QR code without manual API key setup.
             */
            object BundledTelegramConfig {
                const val API_ID: Int = $apiIdValue
                const val API_HASH: String = "$escapedHash"

                fun defaultCredentials(): TelegramCredentials? =
                    if (API_ID > 0 && API_HASH.length >= 16) {
                        TelegramCredentials(API_ID, API_HASH)
                    } else {
                        null
                    }
            }
            """.trimIndent() + System.lineSeparator()
        )
    }
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.drdisagree.teledrive.shared"
        compileSdk = 37
        minSdk = 23
    }

    jvm("desktop")

    sourceSets {
        commonMain {
            kotlin.srcDir(generateBundledTelegramConfig)
            dependencies {
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(project.dependencies.platform(libs.koin.bom))
                implementation(libs.koin.core)
                api(libs.androidx.paging.common)
                api(libs.androidx.room.runtime)
                api(libs.androidx.room.paging)
                api(libs.androidx.sqlite.bundled)
                api(libs.androidx.datastore.preferences.core)
            }
        }
        val jvmCommonMain = create("jvmCommonMain") {
            dependsOn(commonMain.get())
        }
        val jvmCommonTest = create("jvmCommonTest") {
            dependsOn(commonTest.get())
        }
        named("androidMain") {
            dependsOn(jvmCommonMain)
        }
        named("desktopMain") {
            dependsOn(jvmCommonMain)
            dependencies {
                implementation(libs.tdlight.java)
                // Pick the native for the host so cross-platform packages do not
                // carry a second, unused native set (Windows: Linux natives, and
                // vice versa). TDLight loads the matching library at runtime.
                // TDLight publishes macos_arm64 only, so Intel Macs have no build.
                val hostOs = System.getProperty("os.name").lowercase()
                val nativesClassifier = when {
                    hostOs.contains("win") -> "windows_amd64"
                    hostOs.contains("mac") -> "macos_arm64"
                    else -> "linux_amd64_gnu_ssl3"
                }
                implementation("it.tdlight:tdlight-natives:${libs.versions.tdlightNatives.get()}:$nativesClassifier")
            }
        }
        named("desktopTest") {
            dependsOn(jvmCommonTest)
            dependencies {
                implementation(libs.junit)
            }
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspDesktop", libs.androidx.room.compiler)
}
