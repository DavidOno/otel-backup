package dev.otelworkshop.messaging.events;

import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(UUID orderId, String customerId, List<Line> lines) {

    public record Line(String sku, int quantity) {
    }
}
