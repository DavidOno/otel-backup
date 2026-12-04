package dev.otelworkshop.order.shipment;

import dev.otelworkshop.messaging.MqttMessaging;
import dev.otelworkshop.messaging.events.ShipmentDispatchedEvent;
import dev.otelworkshop.messaging.events.Topics;
import dev.otelworkshop.order.domain.OrderService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class ShipmentDispatchedListener {

    private final MqttMessaging messaging;
    private final OrderService orderService;

    ShipmentDispatchedListener(MqttMessaging messaging, OrderService orderService) {
        this.messaging = messaging;
        this.orderService = orderService;
    }

    @EventListener(ApplicationReadyEvent.class)
    void subscribe() {
        messaging.subscribe(Topics.shared("order-service", Topics.SHIPMENT_DISPATCHED), ShipmentDispatchedEvent.class,
                event -> orderService.markShipped(event.orderId(), event.trackingNumber()));
    }
}
