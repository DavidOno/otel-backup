package dev.otelworkshop.fulfillment.shipment;

public class CarrierUnavailableException extends RuntimeException {

    public CarrierUnavailableException(String message) {
        super(message);
    }
}
