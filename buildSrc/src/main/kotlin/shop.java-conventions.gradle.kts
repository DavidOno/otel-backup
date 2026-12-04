// Shared by all modules: Java 21 bytecode and Spring Boot's dependency versions (BOM).
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
}

group = "dev.otelworkshop"
version = "1.0.0-SNAPSHOT"

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}
