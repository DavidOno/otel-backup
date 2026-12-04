package dev.otelworkshop.inventory.reservation;

public class WarehouseUnavailableException extends RuntimeException {

    public WarehouseUnavailableException(String message) {
        super(message);
    }
}
