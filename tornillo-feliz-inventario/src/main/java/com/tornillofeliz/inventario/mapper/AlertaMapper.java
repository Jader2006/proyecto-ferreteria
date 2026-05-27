package com.tornillofeliz.inventario.mapper;

import com.tornillofeliz.inventario.domain.entity.Alerta;
import com.tornillofeliz.inventario.dto.alerta.AlertaResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AlertaMapper {
    @Mapping(target = "productoId", source = "producto.id")
    @Mapping(target = "productoNombre", source = "producto.nombre")
    AlertaResponse toResponse(Alerta alerta);
}
