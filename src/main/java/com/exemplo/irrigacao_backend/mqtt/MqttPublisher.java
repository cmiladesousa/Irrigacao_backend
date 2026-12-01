package com.exemplo.irrigacao_backend.mqtt;

import com.hivemq.client.mqtt.datatypes.MqttQos;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.mqtt.client.support.MqttHeaders;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;

@Component
public class MqttPublisher {
    private final MessageChannel canal;
    private final ObjectMapper mapper;

    public MqttPublisher(@Qualifier("mqttOutputChannel") MessageChannel canal, ObjectMapper mapper) {
        this.canal = canal;
        this.mapper = mapper;
    }

    public void enviarConfiguracao(String id,int intervalo) {
        if(!id.matches("[A-Za-z0-9_-]{1,64}")||intervalo<5||intervalo>3600)throw new IllegalArgumentException("Configuracao invalida");
        String json=mapper.writeValueAsString(Map.of("intervaloSegundos",intervalo));
        if(!canal.send(MessageBuilder.withPayload(json).setHeader(MqttHeaders.TOPIC,"irrigacao/"+id+"/config").setHeader(MqttHeaders.QOS,MqttQos.AT_LEAST_ONCE).setHeader(MqttHeaders.RETAINED,false).build()))throw new IllegalStateException("Envio MQTT recusado");
    }

    public void enviarComando(String id, String acao, String sessao, long seq) {
        if (!id.matches("[A-Za-z0-9_-]{1,64}") || !sessao.matches("[0-9a-f]{16}")
                || !(acao.equals("ON") || acao.equals("OFF")) || seq < 1 || seq > 4294967295L) {
            throw new IllegalArgumentException("Comando invalido");
        }
        String json = mapper.writeValueAsString(Map.of("acao", acao, "sessao", sessao, "seq", seq));
        boolean enviado = canal.send(MessageBuilder.withPayload(json)
                .setHeader(MqttHeaders.TOPIC, "irrigacao/" + id + "/bomba/comando")
                .setHeader(MqttHeaders.QOS, MqttQos.AT_LEAST_ONCE)
                .setHeader(MqttHeaders.RETAINED, false).build());
        if (!enviado) throw new IllegalStateException("Canal MQTT recusou a mensagem");
    }
}
