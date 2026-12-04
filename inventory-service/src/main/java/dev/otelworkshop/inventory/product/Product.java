package dev.otelworkshop.inventory.product;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.math.BigDecimal;

@Entity
public class Product {

    @Id
    private String sku;
    private String name;
    private String category;
    private BigDecimal price;
    private int stock;
    @Version
    private long version;

    protected Product() {
    }

    public void reserve(int quantity) {
        if (quantity > stock) {
            throw new InsufficientStockException(sku, quantity, stock);
        }
        stock -= quantity;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
