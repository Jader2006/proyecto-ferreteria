package com.tornillofeliz.inventario.repository;

import com.tornillofeliz.inventario.domain.entity.Movimiento;
import com.tornillofeliz.inventario.domain.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findTop100ByOrderByFechaDesc();
    long countByTipo(TipoMovimiento tipo);

    @Query("select coalesce(sum(m.total), 0) from Movimiento m where m.tipo = :tipo")
    BigDecimal sumarTotalPorTipo(@Param("tipo") TipoMovimiento tipo);

    @Query("select coalesce(sum(m.total), 0) from Movimiento m where m.tipo = :tipo and m.fecha >= :desde and m.fecha < :hasta")
    BigDecimal sumarTotalPorTipoEntre(@Param("tipo") TipoMovimiento tipo,
                                      @Param("desde") LocalDateTime desde,
                                      @Param("hasta") LocalDateTime hasta);

    @Query(value = """
            select to_char(date_trunc('month', m.fecha), 'YYYY-MM') as periodo,
                   coalesce(sum(m.total), 0) as total
            from movimientos m
            where m.tipo = 'VENTA'
              and m.fecha >= :desde
            group by date_trunc('month', m.fecha)
            order by date_trunc('month', m.fecha)
            """, nativeQuery = true)
    List<Object[]> ventasPorMesDesde(@Param("desde") LocalDateTime desde);

    @Query(value = """
            select p.nombre as producto,
                   coalesce(sum(m.cantidad), 0) as cantidad,
                   coalesce(sum(m.total), 0) as total
            from movimientos m
            join productos p on p.id = m.producto_id
            where m.tipo = 'VENTA'
            group by p.id, p.nombre
            order by coalesce(sum(m.cantidad), 0) desc, p.nombre asc
            limit 5
            """, nativeQuery = true)
    List<Object[]> productosMasVendidos();

    @Query(value = """
            select p.nombre as producto,
                   coalesce(sum(m.cantidad), 0) as cantidad,
                   coalesce(sum(m.total), 0) as total
            from productos p
            left join movimientos m on m.producto_id = p.id
                                    and m.tipo = 'VENTA'
                                    and m.fecha >= :desde
            where p.activo = true
            group by p.id, p.nombre
            order by coalesce(sum(m.cantidad), 0) asc, p.nombre asc
            limit 5
            """, nativeQuery = true)
    List<Object[]> productosMenosVendidosDesde(@Param("desde") LocalDateTime desde);
}
