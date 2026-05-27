package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.dto.movimiento.MovimientoResponse;
import com.tornillofeliz.inventario.mapper.MovimientoMapper;
import com.tornillofeliz.inventario.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final MovimientoMapper movimientoMapper;

    public MovimientoService(MovimientoRepository movimientoRepository, MovimientoMapper movimientoMapper) {
        this.movimientoRepository = movimientoRepository;
        this.movimientoMapper = movimientoMapper;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> ultimosMovimientos() {
        return movimientoRepository.findTop100ByOrderByFechaDesc().stream().map(movimientoMapper::toResponse).toList();
    }
}
