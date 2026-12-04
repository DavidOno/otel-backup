package dev.otelworkshop.inventory.product;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String sku, int requested, int available) {
        super("Requested " + requested + " x " + sku + " but only " + available + " available");
    }
}
