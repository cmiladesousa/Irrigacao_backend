package com.exemplo.irrigacao_backend.controller;

import com.exemplo.irrigacao_backend.service.DispositivoEstadoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dispositivos")
public class DispositivoController {
    private final DispositivoEstadoService service;

    public DispositivoController(DispositivoEstadoService service) {
        this.service = service;
    }

    @GetMapping("/{id}/estado")
    public ResponseEntity<DispositivoEstadoService.Resposta> consultarEstado(
            @PathVariable String id) {
        return service.consultar(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
