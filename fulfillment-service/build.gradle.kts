plugins {
    id("shop.service-conventions")
}

dependencies {
    implementation(project(":shop-messaging"))
    implementation(libs.db.scheduler.starter)
}

openApi(
    name = "fulfillment-api",
    spec = "src/main/resources/openapi/fulfillment-api.yaml",
    library = "spring-boot",
    apiPackage = "dev.otelworkshop.fulfillment.api",
    modelPackage = "dev.otelworkshop.fulfillment.api.model",
    configPackage = "dev.otelworkshop.fulfillment.api.config",
)
