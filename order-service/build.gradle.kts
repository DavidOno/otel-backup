plugins {
    id("shop.service-conventions")
}

dependencies {
    implementation(project(":shop-messaging"))
    implementation("org.springframework.boot:spring-boot-starter-restclient")
}

openApi(
    name = "order-api",
    spec = "src/main/resources/openapi/order-api.yaml",
    library = "spring-boot",
    apiPackage = "dev.otelworkshop.order.api",
    modelPackage = "dev.otelworkshop.order.api.model",
    configPackage = "dev.otelworkshop.order.api.config",
)

// HTTP interface client for the inventory service, generated from its spec
openApi(
    name = "inventory-client",
    spec = "../inventory-service/src/main/resources/openapi/inventory-api.yaml",
    library = "spring-http-interface",
    apiPackage = "dev.otelworkshop.order.inventory.client",
    modelPackage = "dev.otelworkshop.order.inventory.client.model",
)
