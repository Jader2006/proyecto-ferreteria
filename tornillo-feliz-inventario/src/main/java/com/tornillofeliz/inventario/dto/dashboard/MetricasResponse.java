package com.tornillofeliz.inventario.dto.dashboard;

import java.math.BigDecimal;

public record MetricasResponse(
        long totalProductosActivos,
        long totalProveedoresActivos,
        long alertasPendientes,
        long totalVentasRegistradas,
        long totalComprasRegistradas,
        BigDecimal valorTotalVentas,
        BigDecimal valorTotalCompras,
        BigDecimal valorInventarioActual
) {}
