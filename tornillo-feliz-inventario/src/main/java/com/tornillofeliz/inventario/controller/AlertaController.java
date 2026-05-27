package com.tornillofeliz.inventario.controller;

import com.tornillofeliz.inventario.dto.alerta.AlertaResponse;
import com.tornillofeliz.inventario.service.AlertaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.ALERTAS)
public class AlertaController {
    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<AlertaResponse>> listarPendientes() {
        return ResponseEntity.ok(alertaService.listarPendientes());
    }

    @GetMapping
    public ResponseEntity<List<AlertaResponse>> listarHistorial() {
        return ResponseEntity.ok(alertaService.listarHistorial());
    }

    @PutMapping("/{id}/atender")
    public ResponseEntity<AlertaResponse> atender(@PathVariable Long id) {
        return ResponseEntity.ok(alertaService.atender(id));
    }
}
