package com.exemplo.irrigacao_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DispositivoEstadoService {

    private record Estado(String sessao, long seq, long seqInicio,
                          boolean ligada, String motivo, long duracaoMs,
                          int intervaloSegundos, Instant ultimoContato,
                          boolean desconectado) {}

    public record Resposta(String dispositivoId, boolean online,
                           Boolean bombaLigada, String sessao,
                           long seq, long seqInicio, String motivo,
                           long duracaoMs, int intervaloSegundos,
                           Instant ultimoContato) {}

    private final ConcurrentHashMap<String, Estado> estados = new ConcurrentHashMap<>();
    private final long timeoutSegundos;

    public DispositivoEstadoService(
            @Value("${irrigacao.timeout-dispositivo-segundos:20}") long timeoutSegundos) {
        this.timeoutSegundos = timeoutSegundos;
    }

    public boolean registrarEstado(String id, String sessao, long seq, long seqInicio,
                                boolean ligada, String motivo, long duracaoMs,
                                int intervaloSegundos) {
        var aceito = new java.util.concurrent.atomic.AtomicBoolean(false);
        estados.compute(id, (chave, anterior) -> {
            if (anterior != null && anterior.sessao().equals(sessao)
                    && (seq < anterior.seq() || seq == anterior.seq() && (seqInicio < anterior.seqInicio() || seqInicio == anterior.seqInicio() && duracaoMs < anterior.duracaoMs() || seqInicio > 0 && seqInicio == anterior.seqInicio() && !anterior.ligada() && ligada))) return anterior;
            aceito.set(true);
            return new Estado(sessao, seq, seqInicio, ligada, motivo, duracaoMs,
                    intervaloSegundos, Instant.now(), false);
        });
        return aceito.get();
    }

    public void registrarOffline(String id) {
        estados.computeIfPresent(id, (chave, e) -> new Estado(
                e.sessao(), e.seq(), e.seqInicio(), e.ligada(), e.motivo(),
                e.duracaoMs(), e.intervaloSegundos(), e.ultimoContato(), true));
    }

    public Optional<Resposta> consultar(String id) {
        return Optional.ofNullable(estados.get(id)).map(e -> {
            boolean online = !e.desconectado() && Instant.now().isBefore(
                    e.ultimoContato().plusSeconds(timeoutSegundos));
            return new Resposta(id, online, online ? e.ligada() : null,
                    e.sessao(), e.seq(), e.seqInicio(), e.motivo(), e.duracaoMs(),
                    e.intervaloSegundos(), e.ultimoContato());
        });
    }
}
