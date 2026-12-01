package com.exemplo.irrigacao_backend.config;

import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client;
import com.hivemq.client.mqtt.mqtt3.message.connect.Mqtt3Connect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.mqtt.client.core.Mqtt3ClientManager;
import org.springframework.integration.mqtt.client.inbound.Mqtt3MessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.client.outbound.Mqtt3MessageHandler;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableIntegration
public class MqttConfig {
    @Value("${mqtt.broker.url}") private String brokerUrl;
    @Value("${mqtt.client.id}") private String clientId;
    @Value("${mqtt.username}") private String username;
    @Value("${mqtt.password}") private String password;
    @Value("${mqtt.topico.umidade}") private String topicoUmidade;
    @Value("${mqtt.topico.estado}") private String topicoEstado;
    @Value("${mqtt.topico.status}") private String topicoStatus;

    @Bean
    public Mqtt3ClientManager mqttClientManager() {
        URI uri = URI.create(brokerUrl);
        var config = Mqtt3Client.builder()
                .identifier(clientId)
                .serverHost(uri.getHost()).serverPort(uri.getPort())
                .automaticReconnectWithDefaultConfig().build().getConfig();
        var manager = new Mqtt3ClientManager(config);
        manager.setMqttConnect(Mqtt3Connect.builder().cleanSession(true).keepAlive(30)
                .simpleAuth().username(username)
                .password(password.getBytes(StandardCharsets.UTF_8)).applySimpleAuth().build());
        return manager;
    }

    @Bean
    public MessageChannel mqttInputChannel() { return new DirectChannel(); }

    @Bean
    public Mqtt3MessageDrivenChannelAdapter mqttInbound(Mqtt3ClientManager manager) {
        var adapter = new Mqtt3MessageDrivenChannelAdapter(manager, topicoUmidade, topicoEstado, topicoStatus);
        adapter.setQos(MqttQos.AT_LEAST_ONCE);
        adapter.setPayloadType(String.class);
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    @Bean
    public MessageChannel mqttOutputChannel() { return new DirectChannel(); }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutputChannel")
    public MessageHandler mqttOutbound(Mqtt3ClientManager manager) {
        var handler = new Mqtt3MessageHandler(manager);
        handler.setDefaultQos(MqttQos.AT_LEAST_ONCE);
        handler.setDefaultRetained(false);
        handler.setAsync(false);
        return handler;
    }
}
