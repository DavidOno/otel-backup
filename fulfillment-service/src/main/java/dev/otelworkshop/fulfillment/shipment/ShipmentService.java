package dev.otelworkshop.fulfillment.shipment;

import dev.otelworkshop.messaging.MqttMessaging;
import dev.otelworkshop.messaging.events.ShipmentDispatchedEvent;
import dev.otelworkshop.messaging.events.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentService.class);

    private final ShipmentRepository shipments;
    private final CarrierClient carrierClient;
    private final MqttMessaging messaging;

    public ShipmentService(ShipmentRepository shipments, CarrierClient carrierClient, MqttMessaging messaging) {
        this.shipments = shipments;
        this.carrierClient = carrierClient;
        this.messaging = messaging;
    }

    public Shipment createShipment(UUID orderId, String carrier) {
        Shipment shipment = shipments.save(new Shipment(orderId, carrier));
        log.info("Created shipment {} for order {} via {}", shipment.getId(), orderId, carrier);
        return shipment;
    }

    @Transactional
    public void dispatch(UUID shipmentId) {
        Shipment shipment = getShipment(shipmentId);
        if (shipment.getStatus() == Shipment.Status.DISPATCHED) {
            return;
        }
        String trackingNumber = carrierClient.bookPickup(shipment.getCarrier());
        shipment.dispatched(trackingNumber);
        messaging.publish(Topics.SHIPMENT_DISPATCHED, new ShipmentDispatchedEvent(
                shipment.getOrderId(), shipment.getId(), shipment.getCarrier(), trackingNumber));
        log.info("Dispatched shipment {} with tracking number {}", shipmentId, trackingNumber);
    }

    public Shipment getShipment(UUID shipmentId) {
        return shipments.findById(shipmentId).orElseThrow(() -> new ShipmentNotFoundException(shipmentId));
    }

    public List<Shipment> findShipments(UUID orderId, Shipment.Status status) {
        if (orderId != null) {
            return shipments.findByOrderId(orderId).stream()
                    .filter(shipment -> status == null || shipment.getStatus() == status)
                    .toList();
        }
        return status == null
                ? shipments.findAllByOrderByCreatedAtDesc(Limit.of(100))
                : shipments.findByStatusOrderByCreatedAtDesc(status, Limit.of(100));
    }
}
