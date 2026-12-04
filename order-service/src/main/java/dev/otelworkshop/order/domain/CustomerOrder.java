package dev.otelworkshop.order.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class CustomerOrder {

    public enum Status { RESERVED, SHIPPED }

    @Id
    private UUID id;
    private String customerId;
    @Enumerated(EnumType.STRING)
    private Status status;
    private String trackingNumber;
    private Instant createdAt;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_line", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderLine> lines = new ArrayList<>();

    protected CustomerOrder() {
    }

    public CustomerOrder(UUID id, String customerId, List<OrderLine> lines) {
        this.id = id;
        this.customerId = customerId;
        this.status = Status.RESERVED;
        this.createdAt = Instant.now();
        this.lines = new ArrayList<>(lines);
    }

    public void markShipped(String trackingNumber) {
        this.status = Status.SHIPPED;
        this.trackingNumber = trackingNumber;
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Status getStatus() {
        return status;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }
}
