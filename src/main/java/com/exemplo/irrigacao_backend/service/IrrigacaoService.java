package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.mqtt.MqttPublisher;
import com.exemplo.irrigacao_backend.model.Irrigacao;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
@Service
public class IrrigacaoService {
 private final DispositivoEstadoService estados;private final MqttPublisher publisher;private final IrrigacaoRegistroService registros;
 public record Resposta(String dispositivoId,String sessao,long seq,String acao,Instant solicitadoEm,String status,Boolean bombaLigada,String motivo){}
 public IrrigacaoService(DispositivoEstadoService e,MqttPublisher p,IrrigacaoRegistroService r){estados=e;publisher=p;registros=r;}
 public synchronized Resposta comandar(String id,String acao){return comandar(id,acao,"MANUAL",null);}
 public synchronized Resposta comandar(String id,String acao,String tipo,Long planta){
  if(!id.matches("[A-Za-z0-9_-]{1,64}")||!java.util.List.of("ON","OFF").contains(acao))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Comando invalido");
  var r=registros.reservar(id,acao,tipo,planta);
  try{publisher.enviarComando(id,acao,r.getSessao(),r.getSeq());}catch(RuntimeException ex){registros.envioIncerto(id,r.getId());throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Envio incerto; nao repita ON automaticamente");}
  return consultarUltimo(id);
 }
 public Resposta consultarUltimo(String id){var r=registros.ultimo(id);var e=estados.consultar(id).orElse(null);String status=r.getStatus();if(status.equals("EM_EXECUCAO")||status.equals("CONCLUIDA"))status="CONFIRMADO";return new Resposta(id,r.getSessao(),r.getSeq(),r.getAcao(),r.getSolicitadoEm(),status,e==null?null:e.bombaLigada(),e==null?r.getMotivo():e.motivo());}
}
