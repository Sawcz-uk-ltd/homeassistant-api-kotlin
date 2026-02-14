@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinMultiplatformAndroidLibrary)
    alias(libs.plugins.kotlinxSerialization)
    publishing
    signing
    `maven-publish`
}

group = "uk.sawcz"
version = "0.0.0-SNAPSHOT"

val generatedTestDir = layout.buildDirectory.dir("generated/testSecrets/kotlin")
val generateTestSecrets = tasks.register("generateTestSecrets") {
    val apiProperties = Properties().also { it.load(rootProject.file("api.properties").inputStream()) }

    val haWebsocketEndpoint = apiProperties.getProperty("ACCEPTANCE_HA_WEBSOCKET_ENDPOINT")?:providers.environmentVariable("ACCEPTANCE_HA_WEBSOCKET_ENDPOINT").orNull
    val apiKey = apiProperties.getProperty("ACCEPTANCE_API_KEY")?:providers.environmentVariable("ACCEPTANCE_API_KEY").orNull
    val deviceEntityId = apiProperties.getProperty("ACCEPTANCE_DEVICE_ENTITY_ID")?:providers.environmentVariable("ACCEPTANCE_DEVICE_ENTITY_ID").orNull

    outputs.dir(generatedTestDir)

    doLast {
        require(!apiKey.isNullOrBlank()) {
            "Missing ACCEPTANCE_API_KEY (set env var or in api.properties)"
        }
        require(!haWebsocketEndpoint.isNullOrBlank()) {
            "Missing ACCEPTANCE_HA_WEBSOCKET_ENDPOINT (set env var or in api.properties)"
        }
        require(!deviceEntityId.isNullOrBlank()) {
            "Missing ACCEPTANCE_DEVICE_ENTITY_ID (set env var or in api.properties)"
        }

        val outFile =
            generatedTestDir.get().file("test/uk/sawcz/homeassistant/api/TestSecrets.kt").asFile
        outFile.parentFile.mkdirs()

        outFile.writeText(
            """
      package uk.sawcz.homeassistant.api

      internal object TestSecrets {
        const val websocketUrl: String = "$haWebsocketEndpoint"
        const val acceptanceApiKey: String = "$apiKey"
        const val deviceEntityId: String = "$deviceEntityId"
      }
      """.trimIndent()
        )
    }
}

tasks.matching {
    it.name.contains("Test", ignoreCase = true) && it.name.contains(
        "compile",
        ignoreCase = true
    )
}
    .configureEach {
        dependsOn(generateTestSecrets)
    }

kotlin {
    androidLibrary {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }

        namespace = "uk.sawcz.homeassistant.api"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }


    iosArm64()
    iosSimulatorArm64()

    jvm()

    js {
        browser()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        val commonTest by getting {
            kotlin.srcDir(generatedTestDir)
        }
        commonMain.dependencies {
            implementation(libs.ktor.client)
            implementation(libs.ktor.client.cio)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("Home Assistant Kotlin API")
            description.set("A Kotlin multiplatform Home Assistant websocket API wrapper")
            url.set("https://github.com/Sawcz-uk-ltd/homeassistant-api-kotlin")

            licenses {
                license {
                    name.set("MIT")
                    url.set("https://github.com/Sawcz-uk-ltd/homeassistant-api-kotlin/blob/main/LICENSE")
                }
            }
            scm {
                url.set("https://github.com/Sawcz-uk-ltd/homeassistant-api-kotlin")
                connection.set("scm:git:https://github.com/Sawcz-uk-ltd/homeassistant-api-kotlin.git")
                developerConnection.set("scm:git:ssh://git@github.com:Sawcz-uk-ltd/homeassistant-api-kotlin.git")
            }
            developers {
                developer {
                    id.set("chris@sawcz.uk")
                    name.set("Chris Sawczuk")
                    url.set("https://sawcz.uk")
                }
            }
        }
    }

    repositories {
        mavenLocal()
    }
}