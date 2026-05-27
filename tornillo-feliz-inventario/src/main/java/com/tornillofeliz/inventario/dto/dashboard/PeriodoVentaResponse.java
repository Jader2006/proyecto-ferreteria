package com.tornillofeliz.inventario.dto.dashboard;

import java.math.BigDecimal;

public record PeriodoVentaResponse(
        String periodo,
        BigDecimal total
) {}
