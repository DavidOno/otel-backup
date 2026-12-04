package dev.otelworkshop.fulfillment.shipment;

import com.github.kagkarlsson.scheduler.SchedulerClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Creates the shipment for a new order and schedules its dispatch, in one transaction. */
@Service
public class ShipmentPlanner {

    /** Products that are too large for parcel delivery. */
    private static final Set<String> BULKY_SKUS = Set.of("MN-003");

    /** Pick-up slots are booked a few seconds after order placement (warehouse picking time). */
    private static final Duration PICKING_TIME = Duration.ofSeconds(3);

    private final ShipmentService shipmentService;
    private final SchedulerClient scheduler;

    public ShipmentPlanner(ShipmentService shipmentService, SchedulerClient scheduler) {
        this.shipmentService = shipmentService;
        this.scheduler = scheduler;
    }

    @Transactional
    public void planShipment(UUID orderId, List<String> skus) {
        String carrier = skus.stream().anyMatch(BULKY_SKUS::contains)
                ? CarrierClient.FREIGHT_CO
                : CarrierClient.PARCEL_EXPRESS;
        Shipment shipment = shipmentService.createShipment(orderId, carrier);
        scheduler.scheduleIfNotExists(ShipmentTasks.DISPATCH_SHIPMENT
                .instance(shipment.getId().toString())
                .data(new DispatchShipment(shipment.getId()))
                .scheduledTo(Instant.now().plus(PICKING_TIME)));
    }
}
