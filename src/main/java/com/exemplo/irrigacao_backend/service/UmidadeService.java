package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.model.LeituraUmidade;
import com.exemplo.irrigacao_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class UmidadeService {
 private final LeituraUmidadeRepository repository;
 private final PlantaRepository plantas;
 private final DispositivoIoTRepository dispositivos;
 private final AlertaService alertas;
 public UmidadeService(LeituraUmidadeRepository repository,PlantaRepository plantas,DispositivoIoTRepository dispositivos,AlertaService alertas){this.alertas=alertas;this.repository=repository;this.plantas=plantas;this.dispositivos=dispositivos;}
 @Transactional
 public LeituraUmidade registrarLeitura(String dispositivoId,Integer umidade,Integer bruto){
  if(umidade==null||umidade<0||umidade>100)throw new IllegalArgumentException("Umidade fora da faixa valida");
  if(bruto==null||bruto<0||bruto>4095)throw new IllegalArgumentException("Leitura analogica invalida");
  dispositivos.bloquear(dispositivoId);
  var planta=plantas.findByDispositivo_IdentificadorAndAtivaTrue(dispositivoId).orElse(null);
  var leitura=repository.save(new LeituraUmidade(dispositivoId,umidade,bruto,planta==null?null:planta.getId()));
  if(planta!=null)alertas.avaliar(planta,umidade);
  return leitura;
 }
 public Optional<LeituraUmidade> consultarUltima(String dispositivoId){return repository.findFirstByDispositivoIdOrderByDataHoraDesc(dispositivoId);}
 public List<LeituraUmidade> consultarHistorico(String dispositivoId){return repository.findTop100ByDispositivoIdOrderByDataHoraDesc(dispositivoId);}
}
