package dev.otelworkshop.inventory.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String> {

    List<Product> findByCategoryOrderBySku(String category);

    List<Product> findAllByOrderBySku();
}
