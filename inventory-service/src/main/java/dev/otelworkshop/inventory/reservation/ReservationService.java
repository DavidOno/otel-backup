package dev.otelworkshop.inventory.reservation;

import dev.otelworkshop.inventory.product.Product;
import dev.otelworkshop.inventory.product.ProductNotFoundException;
import dev.otelworkshop.inventory.product.ProductRepository;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    /** Anti-scalping rule: no SKU may be reserved more often than this per minute. */
    private static final int PURCHASE_LIMIT_PER_MINUTE = 500;

    private final ProductRepository products;
    private final ReservationRepository reservations;
    private final StockMovementRepository stockMovements;
    private final WarehouseSystemClient warehouse;

    public ReservationService(ProductRepository products, ReservationRepository reservations,
                              StockMovementRepository stockMovements, WarehouseSystemClient warehouse) {
        this.products = products;
        this.reservations = reservations;
        this.stockMovements = stockMovements;
        this.warehouse = warehouse;
    }

    @WithSpan
    @Transactional
    public Reservation reserve(@SpanAttribute("app.order.id") UUID orderId, List<ReservationLine> lines) {
        for (ReservationLine line : lines) {
            Product product = products.findById(line.sku())
                    .orElseThrow(() -> new ProductNotFoundException(line.sku()));
            if (stockMovements.reservedInLastMinute(line.sku()) + line.quantity() > PURCHASE_LIMIT_PER_MINUTE) {
                throw new PurchaseLimitExceededException(line.sku(), PURCHASE_LIMIT_PER_MINUTE);
            }
            product.reserve(line.quantity());
            warehouse.lockStock(line.sku(), line.quantity());
            stockMovements.recordReservation(line.sku(), line.quantity(), orderId);
        }
        Reservation reservation = reservations.save(new Reservation(orderId, lines));
        log.info("Reserved stock for order {} ({} lines)", orderId, lines.size());
        return reservation;
    }
}
