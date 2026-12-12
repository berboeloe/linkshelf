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
    implementation("ch.qos.logback:logback-classic:1.6.8")

    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
