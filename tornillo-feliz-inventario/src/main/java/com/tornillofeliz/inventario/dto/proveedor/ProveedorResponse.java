package com.tornillofeliz.inventario.dto.proveedor;

import java.time.LocalDateTime;

public record ProveedorResponse(
        Long id,
        String nombre,
        String nit,
        String telefono,
        String email,
        String direccion,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {}
