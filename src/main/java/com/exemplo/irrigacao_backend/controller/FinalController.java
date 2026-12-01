package com.exemplo.irrigacao_backend.controller;

import com.exemplo.irrigacao_backend.service.*;
import com.exemplo.irrigacao_backend.mqtt.MqttPublisher;
import com.exemplo.irrigacao_backend.model.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.*;
@RestController @RequestMapping("/api/usuarios/{uid}")
public class FinalController {
 private final CadastroService cadastro;private final IrrigacaoRegistroService registros;private final AlertaService alertas;private final MqttPublisher mqtt;private final DispositivoEstadoService estados;private final ClimaService clima;private final boolean global;
 public FinalController(CadastroService c,IrrigacaoRegistroService r,AlertaService a,MqttPublisher m,DispositivoEstadoService e,ClimaService cl,@Value("${irrigacao.automatico.enabled:false}") boolean g){cadastro=c;registros=r;alertas=a;mqtt=m;estados=e;clima=cl;global=g;}
 @GetMapping("/plantas/{id}/irrigacoes") public List<Irrigacao> historico(@PathVariable Long uid,@PathVariable Long id){return registros.historico(uid,id);}
 @GetMapping("/alertas") public List<Alerta> alertas(@PathVariable Long uid){return alertas.listar(uid);}
 @PutMapping("/alertas/{id}/lido") @ResponseStatus(HttpStatus.NO_CONTENT) public void ler(@PathVariable Long uid,@PathVariable Long id){alertas.ler(uid,id);}
 public record Automatico(@NotNull Boolean habilitado){}
 @GetMapping("/plantas/{id}/automatico") public Map<String,Boolean> consultarAuto(@PathVariable Long uid,@PathVariable Long id){return Map.of("habilitado",cadastro.consultarAutomatico(uid,id),"habilitadoGlobal",global);}
 @PutMapping("/plantas/{id}/automatico") public Map<String,Boolean> configurarAuto(@PathVariable Long uid,@PathVariable Long id,@Valid @RequestBody Automatico a){return Map.of("habilitado",cadastro.configurarAutomatico(uid,id,a.habilitado()),"habilitadoGlobal",global);}
 @PostMapping("/plantas/{id}/monitoramento/sincronizar") public ResponseEntity<Map<String,Object>> sincronizar(@PathVariable Long uid,@PathVariable Long id){
  var p=cadastro.consultarPlanta(uid,id);if(p.dispositivoId()==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Planta sem dispositivo");var e=estados.consultar(p.dispositivoId()).orElse(null);if(e==null||!e.online())throw new ResponseStatusException(HttpStatus.CONFLICT,"Dispositivo offline");
  try{mqtt.enviarConfiguracao(p.dispositivoId(),p.intervaloSegundos());}catch(RuntimeException ex){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Envio incerto");}
  return ResponseEntity.accepted().body(Map.of("intervaloSolicitado",p.intervaloSegundos(),"status","AGUARDANDO_ESTADO"));
 }
 @GetMapping("/plantas/{id}/monitoramento") public Map<String,Object> monitoramento(@PathVariable Long uid,@PathVariable Long id){
  var p=cadastro.consultarPlanta(uid,id);var e=p.dispositivoId()==null?null:estados.consultar(p.dispositivoId()).orElse(null);boolean online=e!=null&&e.online();Map<String,Object> r=new LinkedHashMap<>();r.put("intervaloConfigurado",p.intervaloSegundos());r.put("intervaloDispositivo",online?e.intervaloSegundos():null);r.put("sincronizado",online&&e.intervaloSegundos()==p.intervaloSegundos());return r;
 }
 @GetMapping("/plantas/{id}/clima") public ClimaService.Previsao clima(@PathVariable Long uid,@PathVariable Long id,@RequestParam(required=false) Double lat,@RequestParam(required=false) Double lon){cadastro.consultarPlanta(uid,id);return clima.consultar(lat,lon);}
 @GetMapping("/plantas/{id}/recomendacoes") public Map<String,Object> recomendacoes(@PathVariable Long uid,@PathVariable Long id,@RequestParam(required=false) Double lat,@RequestParam(required=false) Double lon){
  var p=cadastro.consultarPlanta(uid,id);var e=cadastro.estado(uid,id);var h=cadastro.historico(uid,id);var prev=clima.consultar(lat,lon);List<String> mensagens=new ArrayList<>();List<String> meteorologicos=new ArrayList<>();
  mensagens.add("Especie: "+p.nomeEspecie()+". Limites configurados: "+p.umidadeMinima()+"% a "+p.umidadeMaxima()+"%.");
  if(e.leituraDesatualizada()||e.umidade()==null)mensagens.add("Sem leitura atual confiavel; verifique sensor e conexao antes de irrigar.");
  else if(e.umidade()<p.umidadeMinima())mensagens.add("Solo abaixo do limite; avalie a necessidade de irrigacao.");
  else if(e.umidade()>p.umidadeMaxima())mensagens.add("Solo acima do limite; evite nova irrigacao e verifique drenagem.");
  else mensagens.add("Umidade dentro da faixa configurada.");
  if(h.size()>=2&&Objects.equals(h.get(0).getDispositivoId(),p.dispositivoId())&&Objects.equals(h.get(1).getDispositivoId(),p.dispositivoId())){int delta=h.get(0).getUmidade()-h.get(1).getUmidade();mensagens.add("Variacao entre as duas ultimas leituras registradas: "+delta+" pontos percentuais.");}else mensagens.add("Historico insuficiente para avaliar tendencia.");
  if(prev.disponivel()){if(prev.probabilidadeChuva()>=70)meteorologicos.add("Alta probabilidade de chuva hoje; se a planta estiver exposta, reavalie a necessidade de agua.");if(prev.temperaturaMaxima()>=32)meteorologicos.add("Temperatura elevada prevista; acompanhe a umidade do solo.");}else mensagens.add(prev.mensagem());
  return Map.of("plantaId",id,"recomendacoes",mensagens,"alertasMeteorologicos",meteorologicos,"clima",prev);
 }
}
