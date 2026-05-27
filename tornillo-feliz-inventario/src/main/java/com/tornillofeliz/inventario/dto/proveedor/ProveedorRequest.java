package com.tornillofeliz.inventario.dto.proveedor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProveedorRequest(
        @NotBlank(message = "El nombre del proveedor es obligatorio")
        String nombre,
        String nit,
        String telefono,
        @Email(message = "El email no tiene un formato válido")
        String email,
        String direccion
) {}
