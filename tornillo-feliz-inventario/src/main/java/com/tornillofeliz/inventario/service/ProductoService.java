package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Producto;
import com.tornillofeliz.inventario.dto.producto.ProductoRequest;
import com.tornillofeliz.inventario.dto.producto.ProductoResponse;
import com.tornillofeliz.inventario.exception.ApiException;
import com.tornillofeliz.inventario.mapper.ProductoMapper;
import com.tornillofeliz.inventario.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final AlertaService alertaService;

    public ProductoService(ProductoRepository productoRepository,
                           ProductoMapper productoMapper,
                           AlertaService alertaService) {
        this.productoRepository = productoRepository;
        this.productoMapper = productoMapper;
        this.alertaService = alertaService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String q) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return productoRepository.buscarActivos(query).stream().map(productoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return productoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        if (productoRepository.existsByCodigo(request.codigo())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese código");
        }
        Producto producto = productoMapper.toEntity(request);
        producto.setActivo(true);
        Producto saved = productoRepository.save(producto);
        alertaService.validarYGenerarAlertaStock(saved);
        return productoMapper.toResponse(saved);
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarEntidad(id);
        productoRepository.findByCodigo(request.codigo()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "Ya existe otro producto con ese código");
            }
        });
        productoMapper.updateEntity(request, producto);
        Producto saved = productoRepository.save(producto);
        alertaService.validarYGenerarAlertaStock(saved);
        return productoMapper.toResponse(saved);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarStockBajo() {
        return productoRepository.findProductosConStockBajo().stream().map(productoMapper::toResponse).toList();
    }

    public Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }
}
