package com.tornillofeliz.inventario.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(
        String status,
        int code,
        String message,
        List<String> errors,
        LocalDateTime timestamp,
        String path
) {}
