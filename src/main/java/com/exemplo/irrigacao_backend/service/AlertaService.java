package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.model.*;
import com.exemplo.irrigacao_backend.repository.AlertaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.*;
@Service
public class AlertaService {
 private final AlertaRepository repo;private final long intervalo;
 public AlertaService(AlertaRepository r,@Value("${irrigacao.alerta.intervalo-segundos:1800}") long i){repo=r;intervalo=i;}
 // Chamado dentro da transacao de leitura, sob trava do dispositivo.
 @Transactional public void avaliar(Planta p,int umidade){
  int min=p.getConfiguracao().getUmidadeMinima();if(umidade>=min)return;
  var ultimo=repo.findFirstByPlantaIdAndTipoOrderByDataHoraDesc(p.getId(),"BAIXA_UMIDADE").orElse(null);
  if(ultimo!=null&&Instant.now().isBefore(ultimo.getDataHora().plusSeconds(intervalo)))return;
  repo.save(new Alerta(p.getId(),p.getUsuario().getId(),"BAIXA_UMIDADE",p.getNome()+": umidade de "+umidade+"% abaixo do limite de "+min+"%."));
 }
 public List<Alerta> listar(Long uid){return repo.findTop100ByUsuarioIdOrderByDataHoraDesc(uid);}
 @Transactional public void ler(Long uid,Long id){repo.findByIdAndUsuarioId(id,uid).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Alerta nao encontrado")).marcarLido();}
}
