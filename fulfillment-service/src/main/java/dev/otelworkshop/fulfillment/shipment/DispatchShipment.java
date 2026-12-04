package dev.otelworkshop.fulfillment.shipment;

import java.io.Serializable;
import java.util.UUID;

/** Task data of the dispatch-shipment task, persisted by db-scheduler. */
public record DispatchShipment(UUID shipmentId) implements Serializable {
}
