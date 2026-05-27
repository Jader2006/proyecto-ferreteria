package com.tornillofeliz.inventario.mapper;

import com.tornillofeliz.inventario.domain.entity.ProductoProveedor;
import com.tornillofeliz.inventario.dto.productoproveedor.ProductoProveedorResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductoProveedorMapper {
    @Mapping(target = "productoId", source = "producto.id")
    @Mapping(target = "productoNombre", source = "producto.nombre")
    @Mapping(target = "proveedorId", source = "proveedor.id")
    @Mapping(target = "proveedorNombre", source = "proveedor.nombre")
    ProductoProveedorResponse toResponse(ProductoProveedor productoProveedor);
}
