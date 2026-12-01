package com.exemplo.irrigacao_backend.mqtt;

import com.exemplo.irrigacao_backend.service.UmidadeService;
import com.exemplo.irrigacao_backend.service.DispositivoEstadoService;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.core.JacksonException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.client.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class MqttSubscriber {
    private static final Logger logger = LoggerFactory.getLogger(MqttSubscriber.class);
    private final ObjectMapper mapper;
    private final UmidadeService umidadeService;
    private final DispositivoEstadoService estadoService;
    private final com.exemplo.irrigacao_backend.service.IrrigacaoRegistroService registros;

    public MqttSubscriber(ObjectMapper mapper, UmidadeService umidadeService,
                          DispositivoEstadoService estadoService, com.exemplo.irrigacao_backend.service.IrrigacaoRegistroService registros) {
        this.registros=registros;
        this.mapper = mapper;
        this.umidadeService = umidadeService;
        this.estadoService = estadoService;
    }

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public synchronized void receberMensagem(Message<String> mensagem) {
        String topico = mensagem.getHeaders().get(MqttHeaders.RECEIVED_TOPIC, String.class);
        if (topico == null) return;
        // Mensagens retidas podem ser antigas; apenas trafego ao vivo atualiza o estado.
        if (Boolean.TRUE.equals(mensagem.getHeaders().get(MqttHeaders.RECEIVED_RETAINED))) return;
        String[] partes = topico.split("/", -1);
        if (partes.length < 3 || !partes[0].equals("irrigacao")
                || !partes[1].matches("[A-Za-z0-9_-]{1,64}")) return;
        String id = partes[1];
        try {
            JsonNode json = mapper.readTree(mensagem.getPayload());
            if (json == null || !json.isObject()) throw new IllegalArgumentException("JSON invalido");
            // Last Will pode conter apenas {"online":false}.
            if (partes.length == 3 && partes[2].equals("status")) {
                JsonNode online = json.get("online");
                if (online == null || !online.isBoolean()) throw new IllegalArgumentException("status invalido");
                if (!online.asBoolean()) estadoService.registrarOffline(id);
                return;
            }
            if (!id.equals(texto(json, "dispositivoId"))) throw new IllegalArgumentException("ID divergente do topico");
            if (partes.length == 3 && partes[2].equals("umidade")) {
                int umidade = (int) inteiro(json, "umidade", 100);
                int bruto = (int) inteiro(json, "bruto", 4095);
                umidadeService.registrarLeitura(id, umidade, bruto);
                logger.info("Leitura registrada: {} | {}% | bruto={}", id, umidade, bruto);
            } else if (partes.length == 4 && partes[2].equals("bomba") && partes[3].equals("estado")) {
                String sessao = texto(json, "sessao");
                if (!sessao.matches("[0-9a-f]{16}")) throw new IllegalArgumentException("sessao invalida");
                long seq = inteiro(json, "seq", 4294967295L);
                long seqInicio = inteiro(json, "seqInicio", 4294967295L);
                if (seqInicio > seq) throw new IllegalArgumentException("sequencia invalida");
                JsonNode ligada = json.get("ligada");
                if (ligada == null || !ligada.isBoolean()) throw new IllegalArgumentException("estado invalido");
                long duracao = inteiro(json, "duracaoMs", 4294967295L);
                int intervalo = (int) inteiro(json, "intervaloSegundos", 3600);
                if (intervalo < 5) throw new IllegalArgumentException("intervalo invalido");
                if (estadoService.registrarEstado(id, sessao, seq, seqInicio,
                        ligada.asBoolean(), texto(json, "motivo"), duracao, intervalo)) {
                    estadoService.consultar(id).filter(e -> e.online()).ifPresent(e -> registros.observar(id,e));
                }
            }
        } catch (JacksonException | IllegalArgumentException e) {
            logger.warn("Mensagem invalida em {}: {}", topico, e.getMessage());
        }
    }

    private static String texto(JsonNode json, String campo) {
        JsonNode n = json.get(campo);
        if (n == null || !n.isTextual() || n.asText().isBlank() || n.asText().length() > 64)
            throw new IllegalArgumentException("Campo invalido: " + campo);
        return n.asText();
    }

    private static long inteiro(JsonNode json, String campo, long maximo) {
        JsonNode n = json.get(campo);
        if (n == null || !n.isIntegralNumber() || !n.canConvertToLong())
            throw new IllegalArgumentException("Campo invalido: " + campo);
        long valor = n.asLong();
        if (valor < 0 || valor > maximo) throw new IllegalArgumentException("Campo fora da faixa: " + campo);
        return valor;
    }
}
