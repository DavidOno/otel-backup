package dev.otelworkshop.fulfillment.shipment;

import java.util.UUID;

public class ShipmentNotFoundException extends RuntimeException {

    public ShipmentNotFoundException(UUID shipmentId) {
        super("Shipment " + shipmentId + " does not exist");
    }
}
