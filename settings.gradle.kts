rootProject.name = "otel-workshop"

include(
    "shop-messaging",
    "inventory-service",
    "order-service",
    "fulfillment-service",
)

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
