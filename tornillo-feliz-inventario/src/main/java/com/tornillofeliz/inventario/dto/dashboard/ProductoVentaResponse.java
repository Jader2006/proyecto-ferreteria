package com.tornillofeliz.inventario.dto.dashboard;

import java.math.BigDecimal;

public record ProductoVentaResponse(
        String producto,
        long cantidad,
        BigDecimal total
) {}
