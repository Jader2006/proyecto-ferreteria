package com.tornillofeliz.inventario.dto.productoproveedor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ProductoProveedorRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotNull(message = "El proveedor es obligatorio")
        Long proveedorId,

        @NotNull(message = "El precio de compra es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio de compra debe ser mayor a cero")
        BigDecimal precioCompra,

        @NotNull(message = "El tiempo de entrega es obligatorio")
        @Min(value = 0, message = "El tiempo de entrega no puede ser negativo")
        Integer tiempoEntregaDias
) {}
