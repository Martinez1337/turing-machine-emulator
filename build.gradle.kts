val kotlinVersion = "2.2.0"
val cliktVersion = "5.0.3"
val coroutinesVersion = "1.10.2"
val junitVersion = "5.13.4"
val ktlintPluginVersion = "13.1.0"
val ktlintVersion = "1.7.1"

plugins {
    kotlin("jvm") version "2.2.0"
    application
    id("org.jlleitschuh.gradle.ktlint") version "13.1.0"
    id("com.gradleup.shadow") version "9.2.2"
}

group = "ru.itmo.ct.kotlin"
version = "1.0.0"

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("com.github.ajalt.clikt:clikt:$cliktVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter-params:$junitVersion")
}

kotlin {
    jvmToolchain(21)
}

ktlint {
    version = ktlintVersion
    reporters {
        reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.JSON)
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    archiveClassifier.set("")
    destinationDirectory.set(rootProject.layout.projectDirectory.dir("artifacts"))
}

application {
    mainClass.set("turingmachine.MainKt")
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}
