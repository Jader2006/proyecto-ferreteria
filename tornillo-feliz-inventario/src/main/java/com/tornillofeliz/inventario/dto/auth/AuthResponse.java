package com.tornillofeliz.inventario.dto.auth;

import com.tornillofeliz.inventario.domain.enums.Role;

public record AuthResponse(
        String token,
        String tokenType,
        Long expiresIn,
        String nombre,
        String email,
        Role role
) {}
