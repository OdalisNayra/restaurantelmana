package com.utpclass.restaurantelmana.service.reportes;

import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz que define el contrato para las estrategias de generación de reportes
 */
public interface ReporteStrategy {
    
    /**
     * Genera el reporte y devuelve su contenido formateado
     * @return String con el contenido del reporte generado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    String generarReporte() throws SQLException;
    
    /**
     * Obtiene el tipo de reporte que genera esta estrategia
     * @return String que identifica el tipo de reporte
     */
    String getTipoReporte();
    
    /**
     * Obtiene los datos crudos del reporte para procesamiento adicional
     * @return Lista de strings con los datos del reporte
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    List<String> obtenerDatosReporte() throws SQLException;
}