plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
    `maven-publish`
    signing
}

group = "io.dickless"
version = "0.1.0"

repositories { mavenCentral() }

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("io.ktor:ktor-client-core:3.0.3")
    implementation("io.ktor:ktor-client-cio:3.0.3")
    implementation("io.ktor:ktor-client-content-negotiation:3.0.3")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.0.3")
}

kotlin { jvmToolchain(17) }

java {
    withSourcesJar()
    withJavadocJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            artifactId = "dickless-sdk-kotlin"

            pom {
                name.set("dickless-sdk-kotlin")
                description.set("Official Kotlin SDK for the dickless.io API platform")
                url.set("https://dickless.io")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                developers {
                    developer {
                        name.set("Aetherio LLC")
                        email.set("hello@aetherio.co")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/aetherio-llc/dickless-kotlin.git")
                    url.set("https://github.com/aetherio-llc/dickless-kotlin")
                }
            }
        }
    }
}
