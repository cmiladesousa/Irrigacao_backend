package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.LoggerFactory;
import java.time.Instant;
@Service
public class AutomacaoService {
 private final CadastroService cadastro;private final PlantaRepository plantas;private final IrrigacaoRepository repo;private final IrrigacaoService irrigacao;private final DispositivoEstadoService estados;private final boolean habilitada;private final long pausa;
 public AutomacaoService(CadastroService c,PlantaRepository p,IrrigacaoRepository r,IrrigacaoService i,DispositivoEstadoService e,@Value("${irrigacao.automatico.enabled:false}") boolean h,@Value("${irrigacao.automatico.pausa-segundos:300}") long pausa){cadastro=c;plantas=p;repo=r;irrigacao=i;estados=e;habilitada=h;this.pausa=Math.max(300,pausa);}
 @Scheduled(fixedDelay=2000) public void executar(){
  if(!habilitada)return;
  for(Object[] ids:plantas.candidatasAutomaticas())try{avaliar((Long)ids[1],(Long)ids[0]);}catch(RuntimeException ex){LoggerFactory.getLogger(getClass()).debug("Automacao nao executada para planta {}: {}",ids[0],ex.getMessage());}
 }
 private void avaliar(Long uid,Long id){
  var p=cadastro.consultarPlanta(uid,id);var e=cadastro.estado(uid,id);
  if(p.dispositivoId()==null||!e.online()||e.leituraDesatualizada()||e.umidade()==null)return;
  var ciclo=repo.findFirstByPlantaIdAndAcaoOrderByIdDesc(id,"ON").orElse(null);
  var atual=estados.consultar(p.dispositivoId()).orElse(null);if(atual==null||!atual.online())return;
  if(Boolean.TRUE.equals(atual.bombaLigada())){
   if(ciclo!=null&&ciclo.getTipo().equals("AUTOMATICA")&&ciclo.getSessao().equals(atual.sessao())&&ciclo.getSeq()==atual.seqInicio()&&atual.seq()==ciclo.getSeq()&&e.umidade()>=p.umidadeIdeal())irrigacao.comandar(p.dispositivoId(),"OFF","AUTOMATICA",id);
   return;
  }
  if(!Boolean.FALSE.equals(atual.bombaLigada())||e.umidade()>=p.umidadeMinima())return;
  if(ciclo!=null){Instant base=ciclo.getFim()==null?ciclo.getSolicitadoEm():ciclo.getFim();if(Instant.now().isBefore(base.plusSeconds(pausa))||!e.dataHora().isAfter(base))return;}
  irrigacao.comandar(p.dispositivoId(),"ON","AUTOMATICA",id);
 }
}
