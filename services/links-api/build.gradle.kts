plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.serialization") version "2.5.0"
    id("io.ktor.plugin") version "3.6.2"
}

group = "linkshelf"
version = "0.1.0"

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("linkshelf.linksapi.ApplicationKt")
}

ktor {
    fatJar {
        archiveFileName.set("links-api.jar")
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-netty")
    implementation("io.ktor:ktor-server-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    implementation("io.ktor:ktor-server-status-pages")
    implementation("io.ktor:ktor-server-call-id")
    implementation("io.ktor:ktor-server-call-logging")
    implementation("ch.qos.logback:logback-classic:1.6.8")
    implementation("net.logstash.logback:logstash-logback-encoder:9.0")
    implementation("org.postgresql:postgresql:42.7.15")
    implementation("com.zaxxer:HikariCP:7.1.0")
    implementation("org.flywaydb:flyway-core:13.14.0")
    implementation("org.flywaydb:flyway-database-postgresql:13.14.0")

    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation(kotlin("test"))
    testImplementation("org.testcontainers:testcontainers-postgresql:2.0.5")
    testImplementation("io.swagger.parser.v3:swagger-parser:2.1.49")
}

tasks.test {
    useJUnitPlatform()
    // Testcontainers talks to the container engine through a Docker-compatible socket.
    // With rootless Podman that socket lives under XDG_RUNTIME_DIR; Ryuk (Testcontainers'
    // cleanup container) does not run reliably under rootless Podman, so it is disabled.
    val runtimeDir = System.getenv("XDG_RUNTIME_DIR")
    if (System.getenv("DOCKER_HOST") == null && runtimeDir != null) {
        environment("DOCKER_HOST", "unix://$runtimeDir/podman/podman.sock")
    }
    environment("TESTCONTAINERS_RYUK_DISABLED", System.getenv("TESTCONTAINERS_RYUK_DISABLED") ?: "true")
}
