package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.enums.EstadoAlerta;
import com.tornillofeliz.inventario.domain.enums.TipoMovimiento;
import com.tornillofeliz.inventario.dto.dashboard.MetricasResponse;
import com.tornillofeliz.inventario.dto.dashboard.PeriodoVentaResponse;
import com.tornillofeliz.inventario.dto.dashboard.ProductividadResponse;
import com.tornillofeliz.inventario.dto.dashboard.ProductoVentaResponse;
import com.tornillofeliz.inventario.repository.AlertaRepository;
import com.tornillofeliz.inventario.repository.MovimientoRepository;
import com.tornillofeliz.inventario.repository.ProductoRepository;
import com.tornillofeliz.inventario.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final AlertaRepository alertaRepository;
    private final MovimientoRepository movimientoRepository;

    public DashboardService(ProductoRepository productoRepository,
                            ProveedorRepository proveedorRepository,
                            AlertaRepository alertaRepository,
                            MovimientoRepository movimientoRepository) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.alertaRepository = alertaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public MetricasResponse obtenerMetricas() {
        return new MetricasResponse(
                productoRepository.countByActivoTrue(),
                proveedorRepository.countByActivoTrue(),
                alertaRepository.countByEstado(EstadoAlerta.PENDIENTE),
                movimientoRepository.countByTipo(TipoMovimiento.VENTA),
                movimientoRepository.countByTipo(TipoMovimiento.COMPRA),
                movimientoRepository.sumarTotalPorTipo(TipoMovimiento.VENTA),
                movimientoRepository.sumarTotalPorTipo(TipoMovimiento.COMPRA),
                productoRepository.calcularValorInventarioActual()
        );
    }

    @Transactional(readOnly = true)
    public ProductividadResponse obtenerProductividad() {
        LocalDate today = LocalDate.now();
        LocalDateTime inicioDia = today.atStartOfDay();
        LocalDateTime inicioSemana = today.with(DayOfWeek.MONDAY).atStartOfDay();
        LocalDateTime inicioMes = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime manana = today.plusDays(1).atStartOfDay();
        LocalDateTime inicioRangoSeisMeses = YearMonth.from(today).minusMonths(5).atDay(1).atStartOfDay();

        BigDecimal ventasMes = movimientoRepository.sumarTotalPorTipoEntre(TipoMovimiento.VENTA, inicioMes, manana);
        BigDecimal comprasMes = movimientoRepository.sumarTotalPorTipoEntre(TipoMovimiento.COMPRA, inicioMes, manana);

        return new ProductividadResponse(
                movimientoRepository.sumarTotalPorTipoEntre(TipoMovimiento.VENTA, inicioDia, manana),
                movimientoRepository.sumarTotalPorTipoEntre(TipoMovimiento.VENTA, inicioSemana, manana),
                ventasMes,
                comprasMes,
                ventasMes.subtract(comprasMes),
                completarUltimosSeisMeses(movimientoRepository.ventasPorMesDesde(inicioRangoSeisMeses), today),
                mapProductos(movimientoRepository.productosMasVendidos()),
                mapProductos(movimientoRepository.productosMenosVendidosDesde(inicioRangoSeisMeses))
        );
    }

    private List<PeriodoVentaResponse> completarUltimosSeisMeses(List<Object[]> rows, LocalDate today) {
        List<PeriodoVentaResponse> result = new ArrayList<>();
        YearMonth first = YearMonth.from(today).minusMonths(5);

        for (int i = 0; i < 6; i++) {
            YearMonth month = first.plusMonths(i);
            String key = month.toString();
            BigDecimal total = rows.stream()
                    .filter(row -> key.equals(String.valueOf(row[0])))
                    .findFirst()
                    .map(row -> asBigDecimal(row[1]))
                    .orElse(BigDecimal.ZERO);
            result.add(new PeriodoVentaResponse(key, total));
        }

        return result;
    }

    private List<ProductoVentaResponse> mapProductos(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new ProductoVentaResponse(
                        String.valueOf(row[0]),
                        asLong(row[1]),
                        asBigDecimal(row[2])
                ))
                .toList();
    }

    private BigDecimal asBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal number) return number;
        return new BigDecimal(String.valueOf(value));
    }

    private long asLong(Object value) {
        if (value == null) return 0L;
        if (value instanceof Number number) return number.longValue();
        return Long.parseLong(String.valueOf(value));
    }
}
