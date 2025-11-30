package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.service.reportes.ReporteStrategy;
import java.sql.SQLException;

/**
 * Servicio para generar reportes utilizando el patrón Strategy
 */
public class ReporteService {
    private ReporteStrategy estrategia;

    /**
     * Establece la estrategia de generación de reportes
     * @param estrategia Implementación concreta de ReporteStrategy
     */
    public void setEstrategia(ReporteStrategy estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("La estrategia no puede ser nula");
        }
        this.estrategia = estrategia;
    }

    /**
     * Genera el reporte utilizando la estrategia configurada
     * @throws SQLException Si ocurre un error al acceder a los datos
     * @throws IllegalStateException Si no se ha configurado una estrategia
     */
    public String generarReporte() throws SQLException {
    if (estrategia == null) {
        throw new IllegalStateException("Estrategia de reporte no configurada");
    }
    return estrategia.generarReporte();
    }

    /**
     * Obtiene el tipo de reporte de la estrategia actual
     * @return String que identifica el tipo de reporte
     */
    public String getTipoReporte() {
        return estrategia != null ? estrategia.getTipoReporte() : "Ninguna estrategia configurada";
    }
}