package dev.otelworkshop.order.web;

import dev.otelworkshop.order.api.OrdersApi;
import dev.otelworkshop.order.api.model.Order;
import dev.otelworkshop.order.api.model.OrderLine;
import dev.otelworkshop.order.api.model.OrderStatus;
import dev.otelworkshop.order.api.model.PlaceOrderRequest;
import dev.otelworkshop.order.domain.CustomerOrder;
import dev.otelworkshop.order.domain.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
public class OrderController implements OrdersApi {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public ResponseEntity<Order> placeOrder(PlaceOrderRequest request) {
        var lines = request.getLines().stream()
                .map(line -> new dev.otelworkshop.order.domain.OrderLine(line.getSku(), line.getQuantity()))
                .toList();
        CustomerOrder order = orderService.placeOrder(request.getCustomerId(), lines);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(order.getId());
        return ResponseEntity.created(location).body(toApi(order));
    }

    @Override
    public ResponseEntity<Order> getOrder(UUID orderId) {
        return ResponseEntity.ok(toApi(orderService.getOrder(orderId)));
    }

    @Override
    public ResponseEntity<List<Order>> listOrders(OrderStatus status, Integer limit) {
        var domainStatus = status == null ? null : CustomerOrder.Status.valueOf(status.name());
        return ResponseEntity.ok(orderService.listOrders(domainStatus, limit).stream()
                .map(OrderController::toApi)
                .toList());
    }

    private static Order toApi(CustomerOrder order) {
        return new Order(order.getId(), order.getCustomerId(), OrderStatus.valueOf(order.getStatus().name()),
                order.getLines().stream().map(line -> new OrderLine(line.sku(), line.quantity())).toList(),
                order.getCreatedAt().atOffset(ZoneOffset.UTC))
                .trackingNumber(order.getTrackingNumber());
    }
}
