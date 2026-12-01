package com.exemplo.irrigacao_backend.controller;

import com.exemplo.irrigacao_backend.model.LeituraUmidade;
import com.exemplo.irrigacao_backend.service.UmidadeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/umidade")
public class UmidadeController {
 private final UmidadeService service;public UmidadeController(UmidadeService s){service=s;}
 @GetMapping("/{dispositivoId}/atual") public ResponseEntity<LeituraUmidade> consultarAtual(@PathVariable String dispositivoId){return service.consultarUltima(dispositivoId).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}
 @GetMapping("/{dispositivoId}/historico") public List<LeituraUmidade> consultarHistorico(@PathVariable String dispositivoId){return service.consultarHistorico(dispositivoId);}
}
