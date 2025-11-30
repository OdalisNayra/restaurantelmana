package com.utpclass.restaurantelmana.util;

import com.utpclass.restaurantelmana.service.PedidoService;
import com.utpclass.restaurantelmana.service.*;

public class ServiceFactory {
    private ServiceFactory() {
        // Constructor privado para evitar instanciación
    }

    public static Object crearService(String tipoService, String... parametros) {
        switch(tipoService.toLowerCase()) {
            case "administrador":
                return new AdministradorService();
            case "mozo":
                if (parametros.length > 0) {
                    return new MozoService(parametros[0]);
                }
                throw new IllegalArgumentException("Se requiere usuario mozo");
            case "cocina":
                return new CocinaService();
            case "pedido":
                return new PedidoService();
            case "producto":
                return new ProductoService();
            case "notapago":
                return new NotaPagoService();
            case "pendientes":
                return new PendientesService();
            default:
                throw new IllegalArgumentException("Tipo de servicio no soportado: " + tipoService);
        }
    }
}