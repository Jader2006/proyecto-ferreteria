package com.tornillofeliz.inventario.controller;

import com.tornillofeliz.inventario.dto.productoproveedor.ProductoProveedorRequest;
import com.tornillofeliz.inventario.dto.productoproveedor.ProductoProveedorResponse;
import com.tornillofeliz.inventario.service.ProductoProveedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiRoutes.PRODUCTO_PROVEEDORES)
public class ProductoProveedorController {
    private final ProductoProveedorService productoProveedorService;

    public ProductoProveedorController(ProductoProveedorService productoProveedorService) {
        this.productoProveedorService = productoProveedorService;
    }

    @GetMapping
    public ResponseEntity<List<ProductoProveedorResponse>> listar() {
        return ResponseEntity.ok(productoProveedorService.listar());
    }

    @PostMapping
    public ResponseEntity<ProductoProveedorResponse> asociar(@Valid @RequestBody ProductoProveedorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoProveedorService.asociar(request));
    }

    @GetMapping("/producto/{productoId}/mejor-proveedor")
    public ResponseEntity<ProductoProveedorResponse> mejorProveedor(@PathVariable Long productoId) {
        return ResponseEntity.ok(productoProveedorService.mejorProveedor(productoId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        productoProveedorService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
