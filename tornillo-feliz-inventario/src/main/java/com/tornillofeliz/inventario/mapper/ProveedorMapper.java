package com.tornillofeliz.inventario.mapper;

import com.tornillofeliz.inventario.domain.entity.Proveedor;
import com.tornillofeliz.inventario.dto.proveedor.ProveedorRequest;
import com.tornillofeliz.inventario.dto.proveedor.ProveedorResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProveedorMapper {
    Proveedor toEntity(ProveedorRequest request);
    ProveedorResponse toResponse(Proveedor proveedor);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(ProveedorRequest request, @MappingTarget Proveedor proveedor);
}
