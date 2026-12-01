package com.exemplo.irrigacao_backend.controller;

import com.exemplo.irrigacao_backend.service.IrrigacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/irrigacao")
public class IrrigacaoController {
    private final IrrigacaoService service;
    public IrrigacaoController(IrrigacaoService service) { this.service = service; }

    @PostMapping("/{id}/ligar")
    public ResponseEntity<IrrigacaoService.Resposta> ligar(@PathVariable String id) {
        return ResponseEntity.accepted().body(service.comandar(id, "ON"));
    }
    @PostMapping("/{id}/desligar")
    public ResponseEntity<IrrigacaoService.Resposta> desligar(@PathVariable String id) {
        return ResponseEntity.accepted().body(service.comandar(id, "OFF"));
    }
    @GetMapping("/{id}/comando")
    public IrrigacaoService.Resposta consultar(@PathVariable String id) { return service.consultarUltimo(id); }
}
