package com.tornillofeliz.inventario.mapper;

import com.tornillofeliz.inventario.domain.entity.Movimiento;
import com.tornillofeliz.inventario.dto.movimiento.MovimientoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MovimientoMapper {
    @Mapping(target = "productoId", source = "producto.id")
    @Mapping(target = "productoNombre", source = "producto.nombre")
    @Mapping(target = "proveedorId", source = "proveedor.id")
    @Mapping(target = "proveedorNombre", source = "proveedor.nombre")
    @Mapping(target = "usuarioNombre", source = "usuario.nombre")
    MovimientoResponse toResponse(Movimiento movimiento);
}
