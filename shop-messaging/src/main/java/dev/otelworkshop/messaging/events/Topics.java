package dev.otelworkshop.messaging.events;

public final class Topics {

    public static final String ORDER_CREATED = "shop/orders/created";
    public static final String SHIPMENT_DISPATCHED = "shop/shipments/dispatched";

    private Topics() {
    }

    /** MQTT 5 shared subscription: messages are load-balanced across all instances of one consumer group. */
    public static String shared(String group, String topic) {
        return "$share/" + group + "/" + topic;
    }
}
