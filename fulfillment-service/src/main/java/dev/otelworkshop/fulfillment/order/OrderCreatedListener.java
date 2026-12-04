package dev.otelworkshop.fulfillment.order;

import dev.otelworkshop.fulfillment.shipment.ShipmentPlanner;
import dev.otelworkshop.messaging.MqttMessaging;
import dev.otelworkshop.messaging.events.OrderCreatedEvent;
import dev.otelworkshop.messaging.events.Topics;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedListener {

    private final MqttMessaging messaging;
    private final ShipmentPlanner shipmentPlanner;

    OrderCreatedListener(MqttMessaging messaging, ShipmentPlanner shipmentPlanner) {
        this.messaging = messaging;
        this.shipmentPlanner = shipmentPlanner;
    }

    @EventListener(ApplicationReadyEvent.class)
    void subscribe() {
        messaging.subscribe(Topics.shared("fulfillment-service", Topics.ORDER_CREATED), OrderCreatedEvent.class,
                event -> shipmentPlanner.planShipment(event.orderId(),
                        event.lines().stream().map(OrderCreatedEvent.Line::sku).toList()));
    }
}
