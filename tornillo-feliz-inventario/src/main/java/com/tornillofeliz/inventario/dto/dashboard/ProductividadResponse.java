package com.tornillofeliz.inventario.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record ProductividadResponse(
        BigDecimal ventasDia,
        BigDecimal ventasSemana,
        BigDecimal ventasMes,
        BigDecimal comprasMes,
        BigDecimal gananciaEstimadaMes,
        List<PeriodoVentaResponse> ventasUltimosSeisMeses,
        List<ProductoVentaResponse> productosMasVendidos,
        List<ProductoVentaResponse> productosMenosVendidos
) {}
