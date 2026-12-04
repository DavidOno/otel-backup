package dev.otelworkshop.inventory.reservation;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class Reservation {

    @Id
    private UUID id;
    private UUID orderId;
    private Instant createdAt;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reservation_line", joinColumns = @JoinColumn(name = "reservation_id"))
    private List<ReservationLine> lines = new ArrayList<>();

    protected Reservation() {
    }

    public Reservation(UUID orderId, List<ReservationLine> lines) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.createdAt = Instant.now();
        this.lines = new ArrayList<>(lines);
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public List<ReservationLine> getLines() {
        return lines;
    }
}
