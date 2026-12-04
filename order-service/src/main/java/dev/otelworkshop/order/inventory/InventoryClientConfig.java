package dev.otelworkshop.order.inventory;

import dev.otelworkshop.order.inventory.client.ReservationsApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

/** Registers the generated HTTP interface client; base URL and timeouts come from spring.http.serviceclient.inventory.*. */
@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "inventory", types = ReservationsApi.class)
class InventoryClientConfig {
}
