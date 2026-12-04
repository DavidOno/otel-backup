package dev.otelworkshop.inventory.web;

import dev.otelworkshop.inventory.api.ProductsApi;
import dev.otelworkshop.inventory.api.model.Product;
import dev.otelworkshop.inventory.product.ProductNotFoundException;
import dev.otelworkshop.inventory.product.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProductController implements ProductsApi {

    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    @Override
    public ResponseEntity<List<Product>> listProducts(String category) {
        var result = category == null
                ? products.findAllByOrderBySku()
                : products.findByCategoryOrderBySku(category);
        return ResponseEntity.ok(result.stream().map(ProductController::toApi).toList());
    }

    @Override
    public ResponseEntity<Product> getProduct(String sku) {
        return products.findById(sku)
                .map(product -> ResponseEntity.ok(toApi(product)))
                .orElseThrow(() -> new ProductNotFoundException(sku));
    }

    private static Product toApi(dev.otelworkshop.inventory.product.Product product) {
        return new Product(product.getSku(), product.getName(), product.getCategory(),
                product.getPrice().doubleValue(), product.getStock());
    }
}
