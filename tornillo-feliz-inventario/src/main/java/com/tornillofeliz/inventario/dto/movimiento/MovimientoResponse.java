package com.tornillofeliz.inventario.dto.movimiento;

import com.tornillofeliz.inventario.domain.enums.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoResponse(
        Long id,
        TipoMovimiento tipo,
        Long productoId,
        String productoNombre,
        Long proveedorId,
        String proveedorNombre,
        String usuarioNombre,
        Integer cantidad,
        Integer stockAnterior,
        Integer stockNuevo,
        BigDecimal precioUnitario,
        BigDecimal total,
        String observacion,
        LocalDateTime fecha
) {}
