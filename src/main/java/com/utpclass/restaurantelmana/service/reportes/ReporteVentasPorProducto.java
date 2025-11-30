package com.utpclass.restaurantelmana.service.reportes;

import com.utpclass.restaurantelmana.DAO.ItemPedidoDAO;
import java.sql.SQLException;
import java.util.List;

/**
 * Estrategia concreta para generar reportes de ventas por producto
 */
public class ReporteVentasPorProducto implements ReporteStrategy {
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();

    /**
     * Genera y retorna el reporte de ventas por producto formateado
     * @return String con el reporte formateado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    @Override
    public String generarReporte() throws SQLException {
        List<String> datos = obtenerDatosReporte();
        StringBuilder reporte = new StringBuilder();
        reporte.append("\n=== REPORTE DE VENTAS POR PRODUCTO ===\n");
        datos.forEach(linea -> reporte.append(linea).append("\n"));
        reporte.append("=====================================");
        return reporte.toString();
    }

    /**
     * Obtiene el tipo de reporte que genera esta estrategia
     * @return String que identifica el tipo de reporte
     */
    @Override
    public String getTipoReporte() {
        return "Ventas por Producto";
    }

    /**
     * Obtiene los datos crudos para el reporte de ventas por producto
     * @return Lista de strings con los datos del reporte
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    @Override
    public List<String> obtenerDatosReporte() throws SQLException {
        return itemPedidoDAO.obtenerReporteVentasPorProducto();
    }
}