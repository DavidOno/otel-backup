package dev.otelworkshop.messaging.events;

import java.util.UUID;

public record ShipmentDispatchedEvent(UUID orderId, UUID shipmentId, String carrier, String trackingNumber) {
}
