package dev.otelworkshop.messaging;

import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@AutoConfiguration
@EnableConfigurationProperties(MqttProperties.class)
public class MqttAutoConfiguration {

    @Bean(destroyMethod = "disconnect")
    Mqtt5AsyncClient mqttClient(MqttProperties properties) {
        Mqtt5AsyncClient client = MqttClient.builder()
                .useMqttVersion5()
                .identifier(properties.clientId())
                .serverHost(properties.host())
                .serverPort(properties.port())
                .automaticReconnectWithDefaultConfig()
                .buildAsync();
        client.connectWith()
                .cleanStart(true)
                .send()
                .join();
        return client;
    }

    @Bean(destroyMethod = "shutdown")
    ExecutorService mqttHandlerExecutor() {
        return Executors.newFixedThreadPool(4, Thread.ofPlatform().name("mqtt-handler-", 0).factory());
    }

    @Bean
    MqttMessaging mqttMessaging(Mqtt5AsyncClient mqttClient, JsonMapper jsonMapper, ExecutorService mqttHandlerExecutor) {
        return new MqttMessaging(mqttClient, jsonMapper, mqttHandlerExecutor);
    }
}
