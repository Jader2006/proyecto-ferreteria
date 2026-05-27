package com.tornillofeliz.inventario.controller;

import com.tornillofeliz.inventario.dto.dashboard.MetricasResponse;
import com.tornillofeliz.inventario.dto.dashboard.ProductividadResponse;
import com.tornillofeliz.inventario.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.DASHBOARD)
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/metricas")
    public ResponseEntity<MetricasResponse> obtenerMetricas() {
        return ResponseEntity.ok(dashboardService.obtenerMetricas());
    }

    @GetMapping("/productividad")
    public ResponseEntity<ProductividadResponse> obtenerProductividad() {
        return ResponseEntity.ok(dashboardService.obtenerProductividad());
    }
}
