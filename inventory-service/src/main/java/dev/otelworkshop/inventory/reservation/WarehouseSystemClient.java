package dev.otelworkshop.inventory.reservation;

import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Stand-in for the external warehouse management system (WMS) that physically
 * locks stock in the warehouse. Simulates network latency and occasional timeouts.
 */
@Component
public class WarehouseSystemClient {

    @WithSpan
    public void lockStock(@SpanAttribute("app.sku") String sku,
                          @SpanAttribute("app.quantity") int quantity) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        sleep(Duration.ofMillis(random.nextInt(10, 40)));
        if (random.nextInt(100) < 3) {
            sleep(Duration.ofSeconds(2));
            throw new WarehouseUnavailableException("WMS did not confirm lock for " + quantity + " x " + sku + " within 2s");
        }
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
