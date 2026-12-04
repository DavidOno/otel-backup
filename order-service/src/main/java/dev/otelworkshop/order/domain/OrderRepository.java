package dev.otelworkshop.order.domain;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<CustomerOrder, UUID> {

    List<CustomerOrder> findAllByOrderByCreatedAtDesc(Limit limit);

    List<CustomerOrder> findByStatusOrderByCreatedAtDesc(CustomerOrder.Status status, Limit limit);
}
