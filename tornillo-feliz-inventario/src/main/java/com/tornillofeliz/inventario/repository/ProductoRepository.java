package com.tornillofeliz.inventario.repository;

import com.tornillofeliz.inventario.domain.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    long countByActivoTrue();
    List<Producto> findByActivoTrueOrderByNombreAsc();

    @Query("""
            select p from Producto p
            where p.activo = true
            and (:q is null or lower(p.nombre) like lower(concat('%', :q, '%'))
                or lower(p.categoria) like lower(concat('%', :q, '%'))
                or lower(p.codigo) like lower(concat('%', :q, '%')))
            order by p.nombre asc
            """)
    List<Producto> buscarActivos(@Param("q") String q);

    @Query("select p from Producto p where p.activo = true and p.stockActual <= p.stockMinimo order by p.nombre asc")
    List<Producto> findProductosConStockBajo();

    @Query("select coalesce(sum(p.precioVenta * p.stockActual), 0.0) from Producto p where p.activo = true")
    BigDecimal calcularValorInventarioActual();
}
