package dev.otelworkshop.inventory.reservation;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/** Append-only ledger of every stock change. */
@Repository
public class StockMovementRepository {

    private final JdbcClient jdbc;

    public StockMovementRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void recordReservation(String sku, int quantity, UUID orderId) {
        jdbc.sql("insert into stock_movement (sku, quantity, order_id, created_at) values (?, ?, ?, now())")
                .params(sku, -quantity, orderId)
                .update();
    }

    /** Units of the given SKU reserved within the last minute. */
    public int reservedInLastMinute(String sku) {
        return jdbc.sql("""
                        select coalesce(sum(-quantity), 0)
                        from stock_movement
                        where upper(sku) = upper(?) and quantity < 0 and created_at > now() - interval '1 minute'
                        """)
                .param(sku)
                .query(Integer.class)
                .single();
    }
}
