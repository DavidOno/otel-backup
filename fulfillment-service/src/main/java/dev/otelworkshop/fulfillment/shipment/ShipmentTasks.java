package dev.otelworkshop.fulfillment.shipment;

import com.github.kagkarlsson.scheduler.task.FailureHandler;
import com.github.kagkarlsson.scheduler.task.TaskDescriptor;
import com.github.kagkarlsson.scheduler.task.helper.OneTimeTask;
import com.github.kagkarlsson.scheduler.task.helper.RecurringTask;
import com.github.kagkarlsson.scheduler.task.helper.Tasks;
import com.github.kagkarlsson.scheduler.task.schedule.FixedDelay;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.Instant;

@Configuration(proxyBeanMethods = false)
public class ShipmentTasks {

    public static final TaskDescriptor<DispatchShipment> DISPATCH_SHIPMENT =
            TaskDescriptor.of("dispatch-shipment", DispatchShipment.class);

    private static final Logger log = LoggerFactory.getLogger(ShipmentTasks.class);

    /** Books the carrier pickup; retried up to 3 times with exponential backoff (5s, 10s, 20s). */
    @Bean
    OneTimeTask<DispatchShipment> dispatchShipmentTask(ShipmentService shipmentService) {
        return Tasks.oneTime(DISPATCH_SHIPMENT)
                .onFailure(new FailureHandler.MaxRetriesFailureHandler<>(3,
                        new FailureHandler.ExponentialBackoffFailureHandler<>(Duration.ofSeconds(5))))
                .execute((instance, context) -> shipmentService.dispatch(instance.getData().shipmentId()));
    }

    /** Safety net: reports shipments that have been waiting for dispatch for too long. */
    @Bean
    RecurringTask<Void> shipmentReconciliationTask(ShipmentRepository shipments) {
        return Tasks.recurring("shipment-reconciliation", FixedDelay.ofSeconds(30))
                .execute((instance, context) -> {
                    long stuck = shipments.countByStatusAndCreatedAtBefore(
                            Shipment.Status.PENDING, Instant.now().minus(Duration.ofMinutes(2)));
                    if (stuck > 0) {
                        log.warn("{} shipments are pending for more than 2 minutes", stuck);
                    }
                });
    }
}
