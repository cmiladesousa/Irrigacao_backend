package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.model.Irrigacao;
import com.exemplo.irrigacao_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.util.*;
@Service
public class IrrigacaoRegistroService {
 private final IrrigacaoRepository repo;private final DispositivoIoTRepository dispositivos;private final PlantaRepository plantas;private final DispositivoEstadoService estados;
 public IrrigacaoRegistroService(IrrigacaoRepository r,DispositivoIoTRepository d,PlantaRepository p,DispositivoEstadoService e){repo=r;dispositivos=d;plantas=p;estados=e;}
 @Transactional public Irrigacao reservar(String id,String acao,String tipo,Long plantaEsperada){
  var d=dispositivos.bloquear(id).orElseThrow(()->erro(HttpStatus.NOT_FOUND,"Dispositivo nao cadastrado"));
  var p=plantas.findByDispositivo_IdentificadorAndAtivaTrue(id).orElse(null);
  var e=estados.consultar(id).orElseThrow(()->erro(HttpStatus.CONFLICT,"Dispositivo sem estado"));
  if(!e.online()||e.bombaLigada()==null)throw erro(HttpStatus.CONFLICT,"Dispositivo indisponivel");
  if(plantaEsperada!=null&&(p==null||!plantaEsperada.equals(p.getId())))throw erro(HttpStatus.CONFLICT,"Associacao alterada");
  var anterior=repo.findFirstByDispositivoIdAndSessaoOrderBySeqDesc(id,e.sessao()).orElse(null);
  if(acao.equals("ON")){
   if("AUTOMATICA".equals(tipo)&&(p==null||!p.isAutomatico()))throw erro(HttpStatus.CONFLICT,"Automacao desativada para planta");
   if(p==null)throw erro(HttpStatus.CONFLICT,"Associe o dispositivo a uma planta");
   if(Boolean.TRUE.equals(e.bombaLigada()))throw erro(HttpStatus.CONFLICT,"Bomba ja ligada");
   if(anterior!=null&&anterior.getSeq()>e.seq())throw erro(HttpStatus.CONFLICT,"Comando anterior incerto; envie OFF ou reconecte");
  }
  long seq=Math.max(e.seq(),anterior==null?0:anterior.getSeq())+1;
  if(seq>4294967295L)throw erro(HttpStatus.CONFLICT,"Renove sessao do ESP32");
  return repo.saveAndFlush(new Irrigacao(id,e.sessao(),seq,p==null?null:p.getId(),d.getUsuario().getId(),acao,tipo));
 }
 @Transactional public void observar(String id,DispositivoEstadoService.Resposta e){
  if(dispositivos.bloquear(id).isEmpty())return;
  for(var r:repo.findByDispositivoIdAndSessaoNotAndStatusIn(id,e.sessao(),List.of("AGUARDANDO_CONFIRMACAO","ENVIO_INCERTO","SEM_CONFIRMACAO","EM_EXECUCAO")))r.encerrarSessao();
  if(e.seqInicio()>0)repo.findByDispositivoIdAndSessaoAndSeq(id,e.sessao(),e.seqInicio()).filter(r->r.getAcao().equals("ON")).ifPresent(r->r.confirmarInicio(Boolean.TRUE.equals(e.bombaLigada()),e.duracaoMs(),e.motivo(),e.ultimoContato()));
  repo.findByDispositivoIdAndSessaoAndSeq(id,e.sessao(),e.seq()).ifPresent(r->{
   if(r.getAcao().equals("OFF")&&Boolean.FALSE.equals(e.bombaLigada())&&"COMANDO_OFF".equals(e.motivo()))r.confirmarOff(e.motivo());
   if(r.getAcao().equals("ON")&&List.of("RECUSADO_REDE","JA_LIGADA").contains(e.motivo()))r.recusar(e.motivo());
  });
 }
 @Transactional public void envioIncerto(String dispositivo,Long id){dispositivos.bloquear(dispositivo);repo.findById(id).ifPresent(Irrigacao::envioIncerto);}
 @Transactional(readOnly=true) public Irrigacao ultimo(String id){return repo.findFirstByDispositivoIdOrderByIdDesc(id).orElseThrow(()->erro(HttpStatus.NOT_FOUND,"Sem comando registrado"));}
 @Transactional(readOnly=true) public List<Irrigacao> historico(Long uid,Long p){if(plantas.findByIdAndUsuario_IdAndAtivaTrue(p,uid).isEmpty())throw erro(HttpStatus.NOT_FOUND,"Planta nao encontrada");return repo.findTop100ByPlantaIdAndUsuarioIdAndAcaoOrderByIdDesc(p,uid,"ON");}
 private static ResponseStatusException erro(HttpStatus s,String m){return new ResponseStatusException(s,m);}
}
