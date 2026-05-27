package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Producto;
import com.tornillofeliz.inventario.domain.entity.ProductoProveedor;
import com.tornillofeliz.inventario.domain.entity.Proveedor;
import com.tornillofeliz.inventario.dto.productoproveedor.ProductoProveedorRequest;
import com.tornillofeliz.inventario.dto.productoproveedor.ProductoProveedorResponse;
import com.tornillofeliz.inventario.exception.ApiException;
import com.tornillofeliz.inventario.mapper.ProductoProveedorMapper;
import com.tornillofeliz.inventario.repository.ProductoProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoProveedorService {
    private final ProductoProveedorRepository productoProveedorRepository;
    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final ProductoProveedorMapper productoProveedorMapper;

    public ProductoProveedorService(ProductoProveedorRepository productoProveedorRepository,
                                    ProductoService productoService,
                                    ProveedorService proveedorService,
                                    ProductoProveedorMapper productoProveedorMapper) {
        this.productoProveedorRepository = productoProveedorRepository;
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.productoProveedorMapper = productoProveedorMapper;
    }

    @Transactional(readOnly = true)
    public List<ProductoProveedorResponse> listar() {
        return productoProveedorRepository.listarActivosOrdenados()
                .stream().map(productoProveedorMapper::toResponse).toList();
    }

    @Transactional
    public ProductoProveedorResponse asociar(ProductoProveedorRequest request) {
        Producto producto = productoService.buscarEntidad(request.productoId());
        Proveedor proveedor = proveedorService.buscarEntidad(request.proveedorId());

        ProductoProveedor productoProveedor = productoProveedorRepository
                .findByProductoIdAndProveedorId(request.productoId(), request.proveedorId())
                .orElseGet(ProductoProveedor::new);

        productoProveedor.setProducto(producto);
        productoProveedor.setProveedor(proveedor);
        productoProveedor.setPrecioCompra(request.precioCompra());
        productoProveedor.setTiempoEntregaDias(request.tiempoEntregaDias());
        productoProveedor.setActivo(true);

        return productoProveedorMapper.toResponse(productoProveedorRepository.save(productoProveedor));
    }

    @Transactional(readOnly = true)
    public ProductoProveedorResponse mejorProveedor(Long productoId) {
        return productoProveedorRepository.findByProductoIdAndActivoTrueOrderByPrecioCompraAsc(productoId).stream()
                .findFirst()
                .map(productoProveedorMapper::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No hay proveedores activos asociados a este producto"));
    }

    @Transactional
    public void desactivar(Long id) {
        ProductoProveedor productoProveedor = productoProveedorRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Asociacion producto-proveedor no encontrada"));
        productoProveedor.setActivo(false);
        productoProveedorRepository.save(productoProveedor);
    }
}
