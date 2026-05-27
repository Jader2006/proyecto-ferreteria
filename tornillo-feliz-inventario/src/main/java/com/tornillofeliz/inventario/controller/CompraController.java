package com.tornillofeliz.inventario.controller;

import com.tornillofeliz.inventario.dto.movimiento.CompraRequest;
import com.tornillofeliz.inventario.dto.movimiento.MovimientoResponse;
import com.tornillofeliz.inventario.service.InventarioTransaccionalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.COMPRAS)
public class CompraController {
    private final InventarioTransaccionalService inventarioTransaccionalService;

    public CompraController(InventarioTransaccionalService inventarioTransaccionalService) {
        this.inventarioTransaccionalService = inventarioTransaccionalService;
    }

    @PostMapping
    public ResponseEntity<MovimientoResponse> registrarCompra(@Valid @RequestBody CompraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventarioTransaccionalService.registrarCompra(request));
    }
}
