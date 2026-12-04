package dev.otelworkshop.order.inventory;

import org.springframework.http.ProblemDetail;

public class StockNotReservableException extends RuntimeException {

    public StockNotReservableException(ProblemDetail inventoryProblem) {
        super(inventoryProblem != null ? inventoryProblem.getDetail() : "Stock could not be reserved");
    }
}
