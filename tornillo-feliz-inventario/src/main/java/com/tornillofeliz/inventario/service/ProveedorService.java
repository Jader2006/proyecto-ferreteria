package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Proveedor;
import com.tornillofeliz.inventario.dto.proveedor.ProveedorRequest;
import com.tornillofeliz.inventario.dto.proveedor.ProveedorResponse;
import com.tornillofeliz.inventario.exception.ApiException;
import com.tornillofeliz.inventario.mapper.ProveedorMapper;
import com.tornillofeliz.inventario.repository.ProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProveedorService {
    private final ProveedorRepository proveedorRepository;
    private final ProveedorMapper proveedorMapper;

    public ProveedorService(ProveedorRepository proveedorRepository, ProveedorMapper proveedorMapper) {
        this.proveedorRepository = proveedorRepository;
        this.proveedorMapper = proveedorMapper;
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponse> listar(String q) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return proveedorRepository.buscarActivos(query).stream().map(proveedorMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProveedorResponse obtener(Long id) {
        return proveedorMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    public ProveedorResponse crear(ProveedorRequest request) {
        if (request.nit() != null && !request.nit().isBlank() && proveedorRepository.existsByNit(request.nit())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un proveedor con ese NIT");
        }
        Proveedor proveedor = proveedorMapper.toEntity(request);
        proveedor.setActivo(true);
        return proveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Transactional
    public ProveedorResponse actualizar(Long id, ProveedorRequest request) {
        Proveedor proveedor = buscarEntidad(id);
        if (request.nit() != null && !request.nit().isBlank()) {
            proveedorRepository.findByNit(request.nit()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new ApiException(HttpStatus.CONFLICT, "Ya existe otro proveedor con ese NIT");
                }
            });
        }
        proveedorMapper.updateEntity(request, proveedor);
        return proveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Transactional
    public void eliminar(Long id) {
        Proveedor proveedor = buscarEntidad(id);
        proveedor.setActivo(false);
        proveedorRepository.save(proveedor);
    }

    public Proveedor buscarEntidad(Long id) {
        return proveedorRepository.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
    }
}
