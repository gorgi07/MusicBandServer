plugins {
    id("java")
    id("io.freefair.lombok") version "8.12"
}

group = "se.ifmo"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.apache.commons:commons-lang3:3.18.0")
    implementation("io.vertx:vertx-core:4.5.3")
    implementation("ch.qos.logback:logback-classic:1.5.18")
    implementation("org.postgresql:postgresql:42.7.3")
}


tasks.register<Jar>("client") {
    archiveClassifier.set("client")
    from(configurations.runtimeClasspath.get().filter { it.exists() }.map { if (it.isDirectory) it else zipTree(it) })
    manifest {
        attributes(
            mapOf(
                "Class-Path" to configurations.runtimeClasspath.get().files.joinToString(" ") { it.name },
                "Main-Class" to "se.ifmo.client.Main"
            )
        )
    }
    from(sourceSets.main.get().output) {
        exclude("se/ifmo/server/**")
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.register<Jar>("server") {
    archiveClassifier.set("server")
    from(configurations.runtimeClasspath.get().filter { it.exists() }.map { if (it.isDirectory) it else zipTree(it) })
    manifest {
        attributes(
            mapOf(
                "Class-Path" to configurations.runtimeClasspath.get().files.joinToString(" ") { it.name },
                "Main-Class" to "se.ifmo.server.Main"
            )
        )
    }
    from(sourceSets.main.get().output) {
        exclude("se/ifmo/client/**")
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}