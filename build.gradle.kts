
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(ktorLibs.plugins.ktor)
    alias(libs.plugins.kotlin.serialization)
}

group = "id.minion"
version = "1.0.0-SNAPSHOT"

application {
    mainClass.set("id.minion.ApplicationKt")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=${extra["development"] ?: "false"}")
}

ktor {
    openApi {
        // Tells Ktor to read code structures and infer endpoint details
        codeInferenceEnabled = true
    }
}

kotlin {
    jvmToolchain(17)
}

/**
 * Loads key=value pairs from a local, gitignored `.env` file (if present) into the
 * `run` task's environment. application.yaml resolves these via ${VAR:default}.
 * Values already set in the real environment take precedence over the file.
 */
tasks.named<JavaExec>("run") {
    val envFile = rootProject.file(".env")
    if (envFile.exists()) {
        envFile.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
            .forEach { line ->
                val (key, value) = line.split("=", limit = 2)
                if (System.getenv(key.trim()) == null) {
                    environment(key.trim(), value.trim())
                }
            }
    }
}
dependencies {
    // Ktor Server
    implementation(libs.ktor.server.config)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.json)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.auth.jwt)

    // Ktor Client (for calling external APIs)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.logging)

    // Koin DI
    implementation(libs.koin.ktor)
    implementation(libs.koin.logger.slf4j)

    // Exposed ORM
    implementation(libs.exposed.core)
    implementation(libs.exposed.dao)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.java.time)

    // Database drivers
    implementation(libs.hikaricp)           // Connection pooling for MySQL
    implementation(libs.mysql.connector)    // MySQL driver
    implementation(libs.sqlite.jdbc)        // SQLite driver (no pooling needed)

    // Logging
    implementation(libs.logback.classic)

    implementation(libs.mqtt.client)
    implementation(libs.java.jwt)
    implementation(libs.jbcrypt)

    // Documentation
    implementation(libs.ktor.server.openapi)
    implementation(libs.ktor.server.swagger)

    // Ktor Caffeine
    implementation(libs.ktor.caffeine)

    // Testing
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.koin.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(kotlin("test"))
    testImplementation(kotlin("reflect"))
}
