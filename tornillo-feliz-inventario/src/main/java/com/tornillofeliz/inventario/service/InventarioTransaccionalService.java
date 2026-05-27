package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Movimiento;
import com.tornillofeliz.inventario.domain.entity.Producto;
import com.tornillofeliz.inventario.domain.entity.Proveedor;
import com.tornillofeliz.inventario.domain.entity.Usuario;
import com.tornillofeliz.inventario.domain.enums.TipoMovimiento;
import com.tornillofeliz.inventario.dto.movimiento.CompraRequest;
import com.tornillofeliz.inventario.dto.movimiento.MovimientoResponse;
import com.tornillofeliz.inventario.dto.movimiento.VentaRequest;
import com.tornillofeliz.inventario.exception.ApiException;
import com.tornillofeliz.inventario.mapper.MovimientoMapper;
import com.tornillofeliz.inventario.repository.MovimientoRepository;
import com.tornillofeliz.inventario.repository.ProductoRepository;
import com.tornillofeliz.inventario.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class InventarioTransaccionalService {
    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoMapper movimientoMapper;
    private final AlertaService alertaService;

    public InventarioTransaccionalService(ProductoService productoService,
                                          ProveedorService proveedorService,
                                          ProductoRepository productoRepository,
                                          MovimientoRepository movimientoRepository,
                                          UsuarioRepository usuarioRepository,
                                          MovimientoMapper movimientoMapper,
                                          AlertaService alertaService) {
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
        this.usuarioRepository = usuarioRepository;
        this.movimientoMapper = movimientoMapper;
        this.alertaService = alertaService;
    }

    @Transactional
    public MovimientoResponse registrarVenta(VentaRequest request) {
        Producto producto = productoService.buscarEntidad(request.productoId());
        if (producto.getStockActual() < request.cantidad()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Stock insuficiente para registrar la venta");
        }

        int stockAnterior = producto.getStockActual();
        int stockNuevo = stockAnterior - request.cantidad();
        producto.setStockActual(stockNuevo);
        productoRepository.save(producto);

        Movimiento movimiento = crearMovimiento(
                TipoMovimiento.VENTA,
                producto,
                null,
                request.cantidad(),
                stockAnterior,
                stockNuevo,
                producto.getPrecioVenta(),
                request.observacion()
        );

        alertaService.validarYGenerarAlertaStock(producto);
        return movimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }

    @Transactional
    public MovimientoResponse registrarCompra(CompraRequest request) {
        Producto producto = productoService.buscarEntidad(request.productoId());
        Proveedor proveedor = proveedorService.buscarEntidad(request.proveedorId());

        int stockAnterior = producto.getStockActual();
        int stockNuevo = stockAnterior + request.cantidad();
        producto.setStockActual(stockNuevo);
        productoRepository.save(producto);

        Movimiento movimiento = crearMovimiento(
                TipoMovimiento.COMPRA,
                producto,
                proveedor,
                request.cantidad(),
                stockAnterior,
                stockNuevo,
                request.precioUnitario(),
                request.observacion()
        );

        alertaService.cerrarAlertasSiStockRecuperado(producto);
        alertaService.validarYGenerarAlertaStock(producto);
        return movimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }

    private Movimiento crearMovimiento(TipoMovimiento tipo,
                                       Producto producto,
                                       Proveedor proveedor,
                                       Integer cantidad,
                                       Integer stockAnterior,
                                       Integer stockNuevo,
                                       BigDecimal precioUnitario,
                                       String observacion) {
        Movimiento movimiento = new Movimiento();
        movimiento.setTipo(tipo);
        movimiento.setProducto(producto);
        movimiento.setProveedor(proveedor);
        movimiento.setUsuario(usuarioActual());
        movimiento.setCantidad(cantidad);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockNuevo(stockNuevo);
        movimiento.setPrecioUnitario(precioUnitario);
        movimiento.setTotal(precioUnitario.multiply(BigDecimal.valueOf(cantidad)));
        movimiento.setObservacion(observacion);
        return movimiento;
    }

    private Usuario usuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        return usuarioRepository.findByEmail(authentication.getName()).orElse(null);
    }
}
