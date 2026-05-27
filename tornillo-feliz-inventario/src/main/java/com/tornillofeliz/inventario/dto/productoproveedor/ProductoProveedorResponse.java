package com.tornillofeliz.inventario.dto.productoproveedor;

import java.math.BigDecimal;

public record ProductoProveedorResponse(
        Long id,
        Long productoId,
        String productoNombre,
        Long proveedorId,
        String proveedorNombre,
        BigDecimal precioCompra,
        Integer tiempoEntregaDias,
        Boolean activo
) {}
