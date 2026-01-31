import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.2.21"
    id("com.github.johnrengelman.shadow") version "8.1.1"
    id("maven-publish")
}

group = "fun.eternalblue"
version = "1.0"

val mavenRepoUrl = providers.gradleProperty("mavenRepoUrl")
    .orElse(providers.environmentVariable("MAVEN_REPO_URL"))
val mavenRepoUsername = providers.gradleProperty("mavenRepoUsername")
    .orElse(providers.environmentVariable("MAVEN_REPO_USERNAME"))
val mavenRepoPassword = providers.gradleProperty("mavenRepoPassword")
    .orElse(providers.environmentVariable("MAVEN_REPO_PASSWORD"))
val publishConfigured = mavenRepoUrl.isPresent

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.20.4-R0.1-SNAPSHOT")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(8))
    }
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_1_8)
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveVersion.set("")
}

tasks.jar {
    archiveVersion.set("")
}

tasks.build {
    dependsOn(tasks.shadowJar)
    if (publishConfigured) {
        finalizedBy(tasks.publish)
    }
}

tasks.withType<PublishToMavenRepository>().configureEach {
    dependsOn(tasks.jar)
    dependsOn(tasks.shadowJar)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifact(tasks.shadowJar.get())
            groupId = project.group.toString()
            artifactId = project.name.lowercase()
            version = project.version.toString()
        }
    }
    repositories {
        if (publishConfigured) {
            maven {
                url = uri(mavenRepoUrl.get())
                credentials {
                    username = mavenRepoUsername.orNull
                    password = mavenRepoPassword.orNull
                }
                isAllowInsecureProtocol = mavenRepoUrl.get().startsWith("http://")
            }
        }
    }
}
