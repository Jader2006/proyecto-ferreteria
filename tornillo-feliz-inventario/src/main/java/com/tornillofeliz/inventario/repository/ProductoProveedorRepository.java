package com.tornillofeliz.inventario.repository;

import com.tornillofeliz.inventario.domain.entity.ProductoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductoProveedorRepository extends JpaRepository<ProductoProveedor, Long> {
    Optional<ProductoProveedor> findByProductoIdAndProveedorId(Long productoId, Long proveedorId);
    List<ProductoProveedor> findByProductoIdAndActivoTrueOrderByPrecioCompraAsc(Long productoId);

    @Query("select pp from ProductoProveedor pp join pp.producto p join pp.proveedor pr where pp.activo = true order by p.nombre asc, pr.nombre asc")
    List<ProductoProveedor> listarActivosOrdenados();
}
