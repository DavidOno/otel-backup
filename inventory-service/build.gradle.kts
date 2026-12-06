plugins {
    id("shop.service-conventions")
}

dependencies {
    // @WithSpan and @SpanAttribute. Only the annotations: the Java agent brings the implementation.
    implementation(libs.opentelemetry.instrumentation.annotations)
}

openApi(
    name = "inventory-api",
    spec = "src/main/resources/openapi/inventory-api.yaml",
    library = "spring-boot",
    apiPackage = "dev.otelworkshop.inventory.api",
    modelPackage = "dev.otelworkshop.inventory.api.model",
    configPackage = "dev.otelworkshop.inventory.api.config",
)
