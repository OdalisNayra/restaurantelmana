package com.utpclass.restaurantelmana.service.reportes;

import com.utpclass.restaurantelmana.DAO.NotaPagoDAO;
import java.sql.SQLException;
import java.util.List;

/**
 * Estrategia concreta para generar reportes de ventas por mozo
 */
public class ReporteVentasPorMozo implements ReporteStrategy {
    private final NotaPagoDAO notaPagoDAO = new NotaPagoDAO();

    /**
     * Genera y retorna el reporte de ventas por mozo formateado
     * @return String con el reporte formateado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    @Override
    public String generarReporte() throws SQLException {
        List<String> datos = obtenerDatosReporte();
        StringBuilder reporte = new StringBuilder();
        reporte.append("\n=== REPORTE DE VENTAS POR MOZO ===\n");
        datos.forEach(linea -> reporte.append(linea).append("\n"));
        reporte.append("=================================");
        return reporte.toString();
    }

    /**
     * Obtiene el tipo de reporte que genera esta estrategia
     * @return String que identifica el tipo de reporte
     */
    @Override
    public String getTipoReporte() {
        return "Ventas por Mozo";
    }

    /**
     * Obtiene los datos crudos para el reporte de ventas por mozo
     * @return Lista de strings con los datos del reporte
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    @Override
    public List<String> obtenerDatosReporte() throws SQLException {
        return notaPagoDAO.obtenerReporteVentasPorMozo();
    }
}