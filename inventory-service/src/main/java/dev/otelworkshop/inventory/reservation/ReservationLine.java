package dev.otelworkshop.inventory.reservation;

import jakarta.persistence.Embeddable;

@Embeddable
public record ReservationLine(String sku, int quantity) {
}
