package dev.otelworkshop.messaging;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("shop.mqtt")
public record MqttProperties(String host, int port, String clientId) {
}
