package dev.otelworkshop.inventory.web;

import dev.otelworkshop.inventory.api.ReservationsApi;
import dev.otelworkshop.inventory.api.model.Reservation;
import dev.otelworkshop.inventory.api.model.ReservationLine;
import dev.otelworkshop.inventory.api.model.ReservationRequest;
import dev.otelworkshop.inventory.reservation.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReservationController implements ReservationsApi {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public ResponseEntity<Reservation> reserveStock(ReservationRequest request) {
        var lines = request.getLines().stream()
                .map(line -> new dev.otelworkshop.inventory.reservation.ReservationLine(line.getSku(), line.getQuantity()))
                .toList();
        var reservation = reservationService.reserve(request.getOrderId(), lines);
        var body = new Reservation(reservation.getId(), reservation.getOrderId(), reservation.getLines().stream()
                .map(line -> new ReservationLine(line.sku(), line.quantity()))
                .toList());
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}
