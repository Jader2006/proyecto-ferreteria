package com.tornillofeliz.inventario.dto.usuario;

import com.tornillofeliz.inventario.domain.enums.Role;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Role role,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {}
