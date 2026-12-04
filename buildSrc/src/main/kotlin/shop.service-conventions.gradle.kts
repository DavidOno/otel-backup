// A Spring Boot service: web, validation, actuator, JPA with Flyway on Postgres, one executable jar.
plugins {
    id("shop.java-conventions")
    id("org.springframework.boot")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
}

// build/libs/<service>.jar, the name the Dockerfile copies
tasks.bootJar {
    archiveFileName = "${project.name}.jar"
}
tasks.jar {
    enabled = false
}
