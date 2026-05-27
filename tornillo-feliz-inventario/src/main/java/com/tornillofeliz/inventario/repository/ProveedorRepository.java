package com.tornillofeliz.inventario.repository;

import com.tornillofeliz.inventario.domain.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    Optional<Proveedor> findByNit(String nit);
    boolean existsByNit(String nit);
    long countByActivoTrue();
    List<Proveedor> findByActivoTrueOrderByNombreAsc();

    @Query("""
            select p from Proveedor p
            where p.activo = true
            and (:q is null or lower(p.nombre) like lower(concat('%', :q, '%'))
                or lower(p.nit) like lower(concat('%', :q, '%')))
            order by p.nombre asc
            """)
    List<Proveedor> buscarActivos(@Param("q") String q);
}
