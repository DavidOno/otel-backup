package dev.otelworkshop.fulfillment.shipment;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.time.Instant;
import java.util.UUID;

@Entity
public class Shipment {

    public enum Status { PENDING, DISPATCHED }

    @Id
    private UUID id;
    private UUID orderId;
    @Enumerated(EnumType.STRING)
    private Status status;
    private String carrier;
    private String trackingNumber;
    private Instant createdAt;
    private Instant dispatchedAt;

    protected Shipment() {
    }

    public Shipment(UUID orderId, String carrier) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.carrier = carrier;
        this.status = Status.PENDING;
        this.createdAt = Instant.now();
    }

    public void dispatched(String trackingNumber) {
        this.status = Status.DISPATCHED;
        this.trackingNumber = trackingNumber;
        this.dispatchedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Status getStatus() {
        return status;
    }

    public String getCarrier() {
        return carrier;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDispatchedAt() {
        return dispatchedAt;
    }
}
