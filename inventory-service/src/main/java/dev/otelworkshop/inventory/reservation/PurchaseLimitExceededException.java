package dev.otelworkshop.inventory.reservation;

public class PurchaseLimitExceededException extends RuntimeException {

    public PurchaseLimitExceededException(String sku, int limitPerMinute) {
        super("Purchase limit of " + limitPerMinute + " units per minute exceeded for " + sku);
    }
}
