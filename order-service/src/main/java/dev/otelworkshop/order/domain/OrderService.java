package dev.otelworkshop.order.domain;

import dev.otelworkshop.messaging.MqttMessaging;
import dev.otelworkshop.messaging.events.OrderCreatedEvent;
import dev.otelworkshop.messaging.events.Topics;
import dev.otelworkshop.order.inventory.InventoryGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orders;
    private final InventoryGateway inventory;
    private final MqttMessaging messaging;

    public OrderService(OrderRepository orders, InventoryGateway inventory, MqttMessaging messaging) {
        this.orders = orders;
        this.inventory = inventory;
        this.messaging = messaging;
    }

    public CustomerOrder placeOrder(String customerId, List<OrderLine> lines) {
        UUID orderId = UUID.randomUUID();
        inventory.reserveStock(orderId, lines);
        CustomerOrder order = orders.save(new CustomerOrder(orderId, customerId, lines));
        messaging.publish(Topics.ORDER_CREATED, new OrderCreatedEvent(orderId, customerId, lines.stream()
                .map(line -> new OrderCreatedEvent.Line(line.sku(), line.quantity()))
                .toList()));
        log.info("Placed order {} for customer {}", orderId, customerId);
        return order;
    }

    public CustomerOrder getOrder(UUID orderId) {
        return orders.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public List<CustomerOrder> listOrders(CustomerOrder.Status status, int limit) {
        return status == null
                ? orders.findAllByOrderByCreatedAtDesc(Limit.of(limit))
                : orders.findByStatusOrderByCreatedAtDesc(status, Limit.of(limit));
    }

    @Transactional
    public void markShipped(UUID orderId, String trackingNumber) {
        getOrder(orderId).markShipped(trackingNumber);
        log.info("Order {} shipped with tracking number {}", orderId, trackingNumber);
    }
}
