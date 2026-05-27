package com.tornillofeliz.inventario.controller;

import com.tornillofeliz.inventario.dto.movimiento.MovimientoResponse;
import com.tornillofeliz.inventario.service.MovimientoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.MOVIMIENTOS)
public class MovimientoController {
    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponse>> ultimosMovimientos() {
        return ResponseEntity.ok(movimientoService.ultimosMovimientos());
    }
}
