package dev.otelworkshop.order.inventory;

import dev.otelworkshop.order.domain.OrderLine;
import dev.otelworkshop.order.inventory.client.ReservationsApi;
import dev.otelworkshop.order.inventory.client.model.ReservationLine;
import dev.otelworkshop.order.inventory.client.model.ReservationRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

/** Translates inventory-service HTTP errors into domain exceptions. */
@Component
public class InventoryGateway {

    private final ReservationsApi reservations;

    public InventoryGateway(ReservationsApi reservations) {
        this.reservations = reservations;
    }

    public void reserveStock(UUID orderId, List<OrderLine> lines) {
        var request = new ReservationRequest(orderId, lines.stream()
                .map(line -> new ReservationLine(line.sku(), line.quantity()))
                .toList());
        try {
            reservations.reserveStock(request);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT || e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new StockNotReservableException(e.getResponseBodyAs(ProblemDetail.class));
            }
            throw new InventoryUnavailableException(e);
        } catch (RestClientException e) {
            throw new InventoryUnavailableException(e);
        }
    }
}
