package dev.otelworkshop.fulfillment.web;

import dev.otelworkshop.fulfillment.api.ShipmentsApi;
import dev.otelworkshop.fulfillment.api.model.Shipment;
import dev.otelworkshop.fulfillment.api.model.ShipmentStatus;
import dev.otelworkshop.fulfillment.shipment.ShipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
public class ShipmentController implements ShipmentsApi {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @Override
    public ResponseEntity<List<Shipment>> listShipments(UUID orderId, ShipmentStatus status) {
        var domainStatus = status == null
                ? null
                : dev.otelworkshop.fulfillment.shipment.Shipment.Status.valueOf(status.name());
        return ResponseEntity.ok(shipmentService.findShipments(orderId, domainStatus).stream()
                .map(ShipmentController::toApi)
                .toList());
    }

    @Override
    public ResponseEntity<Shipment> getShipment(UUID shipmentId) {
        return ResponseEntity.ok(toApi(shipmentService.getShipment(shipmentId)));
    }

    private static Shipment toApi(dev.otelworkshop.fulfillment.shipment.Shipment shipment) {
        return new Shipment(shipment.getId(), shipment.getOrderId(), ShipmentStatus.valueOf(shipment.getStatus().name()),
                toOffset(shipment.getCreatedAt()))
                .carrier(shipment.getCarrier())
                .trackingNumber(shipment.getTrackingNumber())
                .dispatchedAt(toOffset(shipment.getDispatchedAt()));
    }

    private static OffsetDateTime toOffset(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}
