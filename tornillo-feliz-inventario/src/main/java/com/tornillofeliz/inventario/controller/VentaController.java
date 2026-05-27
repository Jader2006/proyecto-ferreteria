package com.tornillofeliz.inventario.controller;

import com.tornillofeliz.inventario.dto.movimiento.MovimientoResponse;
import com.tornillofeliz.inventario.dto.movimiento.VentaRequest;
import com.tornillofeliz.inventario.service.InventarioTransaccionalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.VENTAS)
public class VentaController {
    private final InventarioTransaccionalService inventarioTransaccionalService;

    public VentaController(InventarioTransaccionalService inventarioTransaccionalService) {
        this.inventarioTransaccionalService = inventarioTransaccionalService;
    }

    @PostMapping
    public ResponseEntity<MovimientoResponse> registrarVenta(@Valid @RequestBody VentaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventarioTransaccionalService.registrarVenta(request));
    }
}
