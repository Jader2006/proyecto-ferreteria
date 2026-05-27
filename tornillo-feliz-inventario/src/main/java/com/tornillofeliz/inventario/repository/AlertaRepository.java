package com.tornillofeliz.inventario.repository;

import com.tornillofeliz.inventario.domain.entity.Alerta;
import com.tornillofeliz.inventario.domain.enums.EstadoAlerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    boolean existsByProductoIdAndEstado(Long productoId, EstadoAlerta estado);
    List<Alerta> findByProductoIdAndEstado(Long productoId, EstadoAlerta estado);
    List<Alerta> findByEstadoOrderByFechaCreacionDesc(EstadoAlerta estado);
    List<Alerta> findTop100ByOrderByFechaCreacionDesc();
    long countByEstado(EstadoAlerta estado);
}
