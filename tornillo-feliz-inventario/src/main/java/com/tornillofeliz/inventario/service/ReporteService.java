package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Movimiento;
import com.tornillofeliz.inventario.repository.MovimientoRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ReporteService {
    private final MovimientoRepository movimientoRepository;

    public ReporteService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional(readOnly = true)
    public byte[] exportarMovimientosExcel() {
        List<Movimiento> movimientos = movimientoRepository.findTop100ByOrderByFechaDesc();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Movimientos");
            Row header = sheet.createRow(0);
            String[] columnas = {"ID", "Fecha", "Tipo", "Producto", "Proveedor", "Usuario", "Cantidad", "Stock anterior", "Stock nuevo", "Precio unitario", "Total", "Observación"};
            for (int i = 0; i < columnas.length; i++) {
                header.createCell(i).setCellValue(columnas[i]);
            }

            int rowIndex = 1;
            for (Movimiento movimiento : movimientos) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(movimiento.getId());
                row.createCell(1).setCellValue(movimiento.getFecha().toString());
                row.createCell(2).setCellValue(movimiento.getTipo().name());
                row.createCell(3).setCellValue(movimiento.getProducto().getNombre());
                row.createCell(4).setCellValue(movimiento.getProveedor() != null ? movimiento.getProveedor().getNombre() : "");
                row.createCell(5).setCellValue(movimiento.getUsuario() != null ? movimiento.getUsuario().getNombre() : "");
                row.createCell(6).setCellValue(movimiento.getCantidad());
                row.createCell(7).setCellValue(movimiento.getStockAnterior());
                row.createCell(8).setCellValue(movimiento.getStockNuevo());
                row.createCell(9).setCellValue(movimiento.getPrecioUnitario().doubleValue());
                row.createCell(10).setCellValue(movimiento.getTotal().doubleValue());
                row.createCell(11).setCellValue(movimiento.getObservacion() != null ? movimiento.getObservacion() : "");
            }

            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No fue posible generar el reporte Excel", e);
        }
    }
}
