package com.exemplo.irrigacao_backend.controller;

import com.exemplo.irrigacao_backend.dto.CadastroDto.*;
import com.exemplo.irrigacao_backend.service.CadastroService;
import com.exemplo.irrigacao_backend.model.LeituraUmidade;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class CadastroController {
 private final CadastroService service;
 public CadastroController(CadastroService service){this.service=service;}
 @PostMapping("/usuarios") @ResponseStatus(HttpStatus.CREATED) public UsuarioResposta usuario(@Valid @RequestBody NovoUsuario d){return service.criarUsuario(d);}
 @PostMapping("/especies") @ResponseStatus(HttpStatus.CREATED) public EspecieResposta especie(@Valid @RequestBody NovaEspecie d){return service.criarEspecie(d);}
 @GetMapping("/especies") public List<EspecieResposta> especies(){return service.listarEspecies();}
 @PostMapping("/usuarios/{uid}/dispositivos") @ResponseStatus(HttpStatus.CREATED) public DispositivoResposta dispositivo(@PathVariable Long uid,@Valid @RequestBody NovoDispositivo d){return service.criarDispositivo(uid,d);}
 @GetMapping("/usuarios/{uid}/dispositivos") public List<DispositivoResposta> dispositivos(@PathVariable Long uid){return service.listarDispositivos(uid);}
 @PostMapping("/usuarios/{uid}/plantas") @ResponseStatus(HttpStatus.CREATED) public PlantaResposta planta(@PathVariable Long uid,@Valid @RequestBody DadosPlanta d){return service.criarPlanta(uid,d);}
 @GetMapping("/usuarios/{uid}/plantas") public List<PlantaResposta> plantas(@PathVariable Long uid){return service.listarPlantas(uid);}
 @GetMapping("/usuarios/{uid}/plantas/{id}") public PlantaResposta consultar(@PathVariable Long uid,@PathVariable Long id){return service.consultarPlanta(uid,id);}
 @PutMapping("/usuarios/{uid}/plantas/{id}") public PlantaResposta editar(@PathVariable Long uid,@PathVariable Long id,@Valid @RequestBody DadosPlanta d){return service.editarPlanta(uid,id,d);}
 @DeleteMapping("/usuarios/{uid}/plantas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long uid,@PathVariable Long id){service.excluirPlanta(uid,id);}
 @PutMapping("/usuarios/{uid}/plantas/{id}/dispositivo/{identificador}") public PlantaResposta associar(@PathVariable Long uid,@PathVariable Long id,@PathVariable String identificador){return service.associar(uid,id,identificador);}
 @DeleteMapping("/usuarios/{uid}/plantas/{id}/dispositivo") public PlantaResposta desassociar(@PathVariable Long uid,@PathVariable Long id){return service.desassociar(uid,id);}
 @GetMapping("/usuarios/{uid}/plantas/{id}/estado") public EstadoPlanta estado(@PathVariable Long uid,@PathVariable Long id){return service.estado(uid,id);}
 @GetMapping("/usuarios/{uid}/plantas/{id}/historico") public List<LeituraUmidade> historico(@PathVariable Long uid,@PathVariable Long id){return service.historico(uid,id);}
}
