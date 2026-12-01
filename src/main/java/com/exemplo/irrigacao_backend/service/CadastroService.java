package com.exemplo.irrigacao_backend.service;

import com.exemplo.irrigacao_backend.model.*;
import com.exemplo.irrigacao_backend.repository.*;
import com.exemplo.irrigacao_backend.dto.CadastroDto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
@Service @Transactional
public class CadastroService {
 private final UsuarioRepository usuarios; private final EspecieRepository especies; private final DispositivoIoTRepository dispositivos; private final PlantaRepository plantas; private final LeituraUmidadeRepository leituras; private final DispositivoEstadoService estados; private final SenhaService senhas;
 private final IrrigacaoRepository irrigacoes;
 private final int minimaPadrao,idealPadrao,maximaPadrao,intervaloPadrao;
 public CadastroService(UsuarioRepository usuarios,EspecieRepository especies,DispositivoIoTRepository dispositivos,PlantaRepository plantas,LeituraUmidadeRepository leituras,DispositivoEstadoService estados,SenhaService senhas,IrrigacaoRepository irrigacoes,@Value("${irrigacao.umidade.minima:30}") int minima,@Value("${irrigacao.umidade.ideal:50}") int ideal,@Value("${irrigacao.umidade.maxima:80}") int maxima,@Value("${irrigacao.intervalo-monitoramento-segundos:5}") int intervalo){this.usuarios=usuarios;this.especies=especies;this.dispositivos=dispositivos;this.plantas=plantas;this.leituras=leituras;this.estados=estados;this.senhas=senhas;this.irrigacoes=irrigacoes;this.minimaPadrao=minima;this.idealPadrao=ideal;this.maximaPadrao=maxima;this.intervaloPadrao=intervalo;}
 public UsuarioResposta criarUsuario(NovoUsuario d){String email=d.email().trim().toLowerCase(Locale.ROOT);if(usuarios.existsByEmail(email))throw conflito("Email ja cadastrado");Usuario u=usuarios.save(new Usuario(d.nome().trim(),email,senhas.gerarHash(d.senha())));return new UsuarioResposta(u.getId(),u.getNome(),u.getEmail());}
 public EspecieResposta criarEspecie(NovaEspecie d){int min=valor(d.umidadeMinima(),minimaPadrao),ideal=valor(d.umidadeIdeal(),idealPadrao),max=valor(d.umidadeMaxima(),maximaPadrao);validarLimites(min,ideal,max,intervaloPadrao);return especieResposta(especies.save(new Especie(d.nomePopular().trim(),d.nomeCientifico(),d.descricao(),min,ideal,max)));}
 public List<EspecieResposta> listarEspecies(){return especies.findAll().stream().map(CadastroService::especieResposta).toList();}
 public DispositivoResposta criarDispositivo(Long uid,NovoDispositivo d){Usuario u=usuario(uid);if(dispositivos.existsByIdentificador(d.identificador()))throw conflito("Identificador ja cadastrado");return dispositivoResposta(dispositivos.save(new DispositivoIoT(d.identificador(),u)));}
 public List<DispositivoResposta> listarDispositivos(Long uid){usuario(uid);return dispositivos.findByUsuario_IdOrderByIdAsc(uid).stream().map(this::dispositivoResposta).toList();}
 public PlantaResposta criarPlanta(Long uid,DadosPlanta d){Usuario u=usuario(uid);Especie e=especie(d.especieId());return plantaResposta(plantas.save(new Planta(u,d.nome().trim(),nomeEspecie(d,e),e,configuracao(d,e))));}
 public List<PlantaResposta> listarPlantas(Long uid){usuario(uid);return plantas.findByUsuario_IdAndAtivaTrueOrderByIdAsc(uid).stream().map(CadastroService::plantaResposta).toList();}
 public PlantaResposta consultarPlanta(Long uid,Long id){return plantaResposta(planta(uid,id));}
 public PlantaResposta editarPlanta(Long uid,Long id,DadosPlanta d){Planta p=bloquearPlanta(uid,id);Especie e=especie(d.especieId());p.editar(d.nome().trim(),nomeEspecie(d,e),e,configuracao(d,e));return plantaResposta(p);}
 public void excluirPlanta(Long uid,Long id){Planta p=bloquearPlanta(uid,id);bloquearDispositivoAtual(p);p.excluir();}
 public PlantaResposta associar(Long uid,Long id,String identificador){Planta p=bloquearPlanta(uid,id);if(p.getDispositivo()!=null&&!p.getDispositivo().getIdentificador().equals(identificador))throw conflito("Desassocie o dispositivo atual primeiro");DispositivoIoT d=dispositivos.bloquear(identificador).orElseThrow(()->naoEncontrado("Dispositivo nao cadastrado"));if(!d.getUsuario().getId().equals(uid))throw naoEncontrado("Dispositivo nao cadastrado para este usuario");var ocupada=plantas.findByDispositivo_IdentificadorAndAtivaTrue(identificador);if(ocupada.isPresent()&&!ocupada.get().getId().equals(id))throw conflito("Dispositivo ja associado a outra planta");if(p.getDispositivo()!=null&&!p.getDispositivo().getIdentificador().equals(identificador))throw conflito("Desassocie o dispositivo atual primeiro");p.associar(d);plantas.saveAndFlush(p);return plantaResposta(p);}
 public PlantaResposta desassociar(Long uid,Long id){Planta p=bloquearPlanta(uid,id);bloquearDispositivoAtual(p);p.associar(null);return plantaResposta(p);}
 public boolean configurarAutomatico(Long uid,Long id,boolean ativo){Planta p=bloquearPlanta(uid,id);p.configurarAutomatico(ativo);return p.isAutomatico();}
 public boolean consultarAutomatico(Long uid,Long id){return planta(uid,id).isAutomatico();}
 public List<LeituraUmidade> historico(Long uid,Long id){planta(uid,id);return leituras.findTop100ByPlantaIdOrderByDataHoraDesc(id);}
 public EstadoPlanta estado(Long uid,Long id){Planta p=planta(uid,id);String disp=p.getDispositivo()==null?null:p.getDispositivo().getIdentificador();var estado=disp==null?null:estados.consultar(disp).orElse(null);boolean online=estado!=null&&estado.online();var leitura=disp==null?null:leituras.findFirstByPlantaIdAndDispositivoIdAndDataHoraGreaterThanEqualOrderByDataHoraDesc(id,disp,p.getAssociadoEm()).orElse(null);if(leitura==null)return new EstadoPlanta(id,disp,online,online?estado.bombaLigada():null,null,null,true,"SEM_LEITURA",null);int um=leitura.getUmidade();var c=p.getConfiguracao();long intervalo=online?estado.intervaloSegundos():c.getIntervaloSegundos();boolean antiga=!online||!Instant.now().isBefore(leitura.getDataHora().plusSeconds(Math.max(20,intervalo*3L)));String classificacao=um<c.getUmidadeMinima()?"SOLO_SECO":um>c.getUmidadeMaxima()?"SOLO_MUITO_UMIDO":"SOLO_ADEQUADO";return new EstadoPlanta(id,disp,online,online?estado.bombaLigada():null,um,leitura.getDataHora(),antiga,classificacao,antiga?null:um<c.getUmidadeMinima());}
 private void bloquearDispositivoAtual(Planta p){if(p.getDispositivo()!=null){String id=p.getDispositivo().getIdentificador();dispositivos.bloquear(id);var e=estados.consultar(id).orElse(null);var r=irrigacoes.findFirstByDispositivoIdOrderByIdDesc(id).orElse(null);if(e!=null&&Boolean.TRUE.equals(e.bombaLigada())||r!=null&&(e==null||!e.online()||r.getSessao().equals(e.sessao())&&r.getSeq()>e.seq()))throw conflito("Confirme bomba desligada antes de desvincular");}}
 private Usuario usuario(Long id){return usuarios.findById(id).orElseThrow(()->naoEncontrado("Usuario nao encontrado"));}
 private Planta planta(Long uid,Long id){return plantas.findByIdAndUsuario_IdAndAtivaTrue(id,uid).orElseThrow(()->naoEncontrado("Planta nao encontrada"));}
 private Planta bloquearPlanta(Long uid,Long id){return plantas.bloquear(id,uid).orElseThrow(()->naoEncontrado("Planta nao encontrada"));}
 private Especie especie(Long id){return id==null?null:especies.findById(id).orElseThrow(()->naoEncontrado("Especie nao encontrada"));}
 private String nomeEspecie(DadosPlanta d,Especie e){if(e!=null)return e.getNomePopular();if(d.nomeEspecie()==null||d.nomeEspecie().isBlank())throw invalido("Informe nomeEspecie ou especieId");return d.nomeEspecie().trim();}
 private ConfiguracaoMonitoramento configuracao(DadosPlanta d,Especie e){int min=valor(d.umidadeMinima(),e==null?minimaPadrao:valor(e.getUmidadeMinima(),minimaPadrao));int ideal=valor(d.umidadeIdeal(),e==null?idealPadrao:valor(e.getUmidadeIdeal(),idealPadrao));int max=valor(d.umidadeMaxima(),e==null?maximaPadrao:valor(e.getUmidadeMaxima(),maximaPadrao));int intervalo=valor(d.intervaloSegundos(),intervaloPadrao);validarLimites(min,ideal,max,intervalo);return new ConfiguracaoMonitoramento(min,ideal,max,intervalo);}
 private static int valor(Integer v,int padrao){return v==null?padrao:v;}
 private static void validarLimites(int min,int ideal,int max,int intervalo){if(min<0||min>=ideal||ideal>max||max>100||intervalo<5||intervalo>3600)throw invalido("Use 0 <= minima < ideal <= maxima <= 100 e intervalo de 5 a 3600 segundos");}
 private static PlantaResposta plantaResposta(Planta p){var c=p.getConfiguracao();return new PlantaResposta(p.getId(),p.getUsuario().getId(),p.getNome(),p.getNomeEspecie(),p.getEspecie()==null?null:p.getEspecie().getId(),p.getDispositivo()==null?null:p.getDispositivo().getIdentificador(),c.getUmidadeMinima(),c.getUmidadeIdeal(),c.getUmidadeMaxima(),c.getIntervaloSegundos());}
 private static EspecieResposta especieResposta(Especie e){return new EspecieResposta(e.getId(),e.getNomePopular(),e.getNomeCientifico(),e.getDescricao(),e.getUmidadeMinima(),e.getUmidadeIdeal(),e.getUmidadeMaxima());}
 private DispositivoResposta dispositivoResposta(DispositivoIoT d){var e=estados.consultar(d.getIdentificador()).orElse(null);boolean online=e!=null&&e.online();return new DispositivoResposta(d.getId(),d.getIdentificador(),d.getUsuario().getId(),online,online?e.bombaLigada():null,e==null?null:e.ultimoContato());}
 private static ResponseStatusException naoEncontrado(String m){return new ResponseStatusException(HttpStatus.NOT_FOUND,m);}
 private static ResponseStatusException conflito(String m){return new ResponseStatusException(HttpStatus.CONFLICT,m);}
 private static ResponseStatusException invalido(String m){return new ResponseStatusException(HttpStatus.BAD_REQUEST,m);}
}
