// Shared MQTT 5 messaging (HiveMQ client) and event contracts used by the shop services
plugins {
    id("shop.java-conventions")
    `java-library`
}

dependencies {
    api("org.springframework.boot:spring-boot-autoconfigure")
    api("org.springframework.boot:spring-boot-jackson")
    api(libs.hivemq.mqtt.client)
    implementation("org.slf4j:slf4j-api")
}
