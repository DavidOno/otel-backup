package dev.otelworkshop.fulfillment.shipment;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<Shipment, UUID> {

    List<Shipment> findByOrderId(UUID orderId);

    List<Shipment> findByStatusOrderByCreatedAtDesc(Shipment.Status status, Limit limit);

    List<Shipment> findAllByOrderByCreatedAtDesc(Limit limit);

    long countByStatusAndCreatedAtBefore(Shipment.Status status, Instant createdBefore);
}
