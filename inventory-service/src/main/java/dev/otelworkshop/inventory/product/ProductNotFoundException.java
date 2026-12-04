package dev.otelworkshop.inventory.product;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String sku) {
        super("Product " + sku + " does not exist");
    }
}
