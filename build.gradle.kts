group = "nl.onzesmp"
version = "1.14.58"
description = "OnzeSMPBeta all-in-one survival plugin"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

plugins {
    java
    id("com.gradleup.shadow") version "8.3.5"
    id("com.diffplug.spotless") version "6.25.0"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://jitpack.io/")
}

dependencies {
    // Provided by the server at runtime — never bundled.
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    // Optional integrations; the plugin degrades gracefully when absent.
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1") { isTransitive = false }
    compileOnly("me.clip:placeholderapi:2.11.6") { isTransitive = false }
    compileOnly("net.luckperms:api:5.4")
}

tasks {
    // All dependencies above are compileOnly, so the shadow jar is effectively the plugin jar.
    shadowJar {
        archiveBaseName = "OnzeSMPBeta"
        archiveVersion = "1.14.58"
        archiveClassifier = ""
    }
    build { dependsOn(shadowJar) }

    compileJava {
        options.encoding = "UTF-8"
        options.release = 21
    }

    javadoc {
        options.encoding = "UTF-8"
        (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:none", true)
    }

    processResources {
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }
}

spotless {
    encoding = Charsets.UTF_8
    java {
        // Formatting only: never reorder or reformat decompiled legacy code wholesale.
        targetExclude("src/main/java/onzesmp/plugin/**")
        palantirJavaFormat()
        removeUnusedImports()
    }
}
