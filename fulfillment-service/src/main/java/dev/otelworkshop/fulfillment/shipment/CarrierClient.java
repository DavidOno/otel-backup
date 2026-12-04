package dev.otelworkshop.fulfillment.shipment;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Stand-in for the carriers' booking APIs. Simulates latency and each carrier's
 * typical reliability; returns the tracking number of the booked shipment.
 */
@Component
public class CarrierClient {

    public static final String PARCEL_EXPRESS = "ParcelExpress";
    public static final String FREIGHT_CO = "FreightCo";

    private static final Map<String, Integer> FAILURE_RATE_PERCENT = Map.of(PARCEL_EXPRESS, 5, FREIGHT_CO, 50);

    public String bookPickup(String carrier) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        sleep(Duration.ofMillis(random.nextInt(80, 400)));
        if (random.nextInt(100) < FAILURE_RATE_PERCENT.get(carrier)) {
            throw new CarrierUnavailableException(carrier + " booking API responded with 503 Service Unavailable");
        }
        return carrier.substring(0, 2).toUpperCase() + random.nextLong(100_000_000L, 999_999_999L);
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
