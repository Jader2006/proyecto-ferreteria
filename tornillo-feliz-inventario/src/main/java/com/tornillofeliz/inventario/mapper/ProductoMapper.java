package com.tornillofeliz.inventario.mapper;

import com.tornillofeliz.inventario.domain.entity.Producto;
import com.tornillofeliz.inventario.dto.producto.ProductoRequest;
import com.tornillofeliz.inventario.dto.producto.ProductoResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductoMapper {
    Producto toEntity(ProductoRequest request);
    ProductoResponse toResponse(Producto producto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(ProductoRequest request, @MappingTarget Producto producto);
}
