package com.tornillofeliz.inventario.dto.alerta;

import com.tornillofeliz.inventario.domain.enums.EstadoAlerta;
import com.tornillofeliz.inventario.domain.enums.TipoAlerta;
import java.time.LocalDateTime;

public record AlertaResponse(
        Long id,
        Long productoId,
        String productoNombre,
        TipoAlerta tipo,
        EstadoAlerta estado,
        String mensaje,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaAtencion
) {}
