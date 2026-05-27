package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Alerta;
import com.tornillofeliz.inventario.domain.entity.Producto;
import com.tornillofeliz.inventario.domain.enums.EstadoAlerta;
import com.tornillofeliz.inventario.domain.enums.TipoAlerta;
import com.tornillofeliz.inventario.dto.alerta.AlertaResponse;
import com.tornillofeliz.inventario.exception.ApiException;
import com.tornillofeliz.inventario.mapper.AlertaMapper;
import com.tornillofeliz.inventario.repository.AlertaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertaService {
    private final AlertaRepository alertaRepository;
    private final AlertaMapper alertaMapper;

    public AlertaService(AlertaRepository alertaRepository, AlertaMapper alertaMapper) {
        this.alertaRepository = alertaRepository;
        this.alertaMapper = alertaMapper;
    }

    @Transactional
    public void validarYGenerarAlertaStock(Producto producto) {
        if (producto.getStockActual() <= producto.getStockMinimo()
                && !alertaRepository.existsByProductoIdAndEstado(producto.getId(), EstadoAlerta.PENDIENTE)) {
            Alerta alerta = new Alerta();
            alerta.setProducto(producto);
            alerta.setTipo(TipoAlerta.BAJO_STOCK);
            alerta.setEstado(EstadoAlerta.PENDIENTE);
            alerta.setMensaje("Stock bajo para " + producto.getNombre()
                    + ". Stock actual: " + producto.getStockActual()
                    + ", mínimo: " + producto.getStockMinimo());
            alertaRepository.save(alerta);
        }
    }

    @Transactional
    public void cerrarAlertasSiStockRecuperado(Producto producto) {
        if (producto.getStockActual() > producto.getStockMinimo()) {
            alertaRepository.findByProductoIdAndEstado(producto.getId(), EstadoAlerta.PENDIENTE)
                    .forEach(alerta -> {
                        alerta.setEstado(EstadoAlerta.ATENDIDA);
                        alerta.setFechaAtencion(LocalDateTime.now());
                        alertaRepository.save(alerta);
                    });
        }
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> listarPendientes() {
        return alertaRepository.findByEstadoOrderByFechaCreacionDesc(EstadoAlerta.PENDIENTE)
                .stream().map(alertaMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> listarHistorial() {
        return alertaRepository.findTop100ByOrderByFechaCreacionDesc()
                .stream().map(alertaMapper::toResponse).toList();
    }

    @Transactional
    public AlertaResponse atender(Long id) {
        Alerta alerta = alertaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Alerta no encontrada"));
        alerta.setEstado(EstadoAlerta.ATENDIDA);
        alerta.setFechaAtencion(LocalDateTime.now());
        return alertaMapper.toResponse(alertaRepository.save(alerta));
    }
}
