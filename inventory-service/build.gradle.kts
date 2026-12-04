plugins {
    id("shop.service-conventions")
}

openApi(
    name = "inventory-api",
    spec = "src/main/resources/openapi/inventory-api.yaml",
    library = "spring-boot",
    apiPackage = "dev.otelworkshop.inventory.api",
    modelPackage = "dev.otelworkshop.inventory.api.model",
    configPackage = "dev.otelworkshop.inventory.api.config",
)
