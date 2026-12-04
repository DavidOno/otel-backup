package dev.otelworkshop.messaging;

import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.hivemq.client.mqtt.mqtt5.message.publish.Mqtt5Publish;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Thin wrapper around the HiveMQ MQTT 5 client: publishes events as JSON and
 * dispatches incoming messages to typed handlers on an application executor.
 */
public class MqttMessaging {

    private static final Logger log = LoggerFactory.getLogger(MqttMessaging.class);

    private final Mqtt5AsyncClient client;
    private final JsonMapper jsonMapper;
    private final Executor handlerExecutor;

    public MqttMessaging(Mqtt5AsyncClient client, JsonMapper jsonMapper, Executor handlerExecutor) {
        this.client = client;
        this.jsonMapper = jsonMapper;
        this.handlerExecutor = handlerExecutor;
    }

    public void publish(String topic, Object event) {
        client.publishWith()
                .topic(topic)
                .qos(MqttQos.AT_LEAST_ONCE)
                .contentType("application/json")
                .payload(jsonMapper.writeValueAsBytes(event))
                .send()
                .join();
        log.debug("Published {} to {}", event.getClass().getSimpleName(), topic);
    }

    public <T> void subscribe(String topicFilter, Class<T> eventType, Consumer<T> handler) {
        client.subscribeWith()
                .topicFilter(topicFilter)
                .qos(MqttQos.AT_LEAST_ONCE)
                .callback(message -> handle(message, eventType, handler))
                .executor(handlerExecutor)
                .send()
                .join();
        log.info("Subscribed to {}", topicFilter);
    }

    private <T> void handle(Mqtt5Publish message, Class<T> eventType, Consumer<T> handler) {
        try {
            handler.accept(jsonMapper.readValue(message.getPayloadAsBytes(), eventType));
        } catch (RuntimeException e) {
            log.error("Failed to handle message on {}", message.getTopic(), e);
        }
    }
}
