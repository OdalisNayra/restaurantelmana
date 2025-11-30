package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CierreDiaService {
    private final NotaPagoDAO notaPagoDAO = new NotaPagoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();

    /**
     * Realiza todas las operaciones necesarias para cerrar el día en el restaurante
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void cerrarDia() throws SQLException {
        // 1. Marcar notas no pagadas como "no_pagado"
        notaPagoDAO.actualizarNotasPendientesANoPagadas();
        
        // 2. Cerrar pedidos activos
        pedidoDAO.cerrarPedidosDelDia();
        
        // 3. Generar reportes detallados
        generarReportes();
    }

    /**
     * Genera reportes detallados del día
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private void generarReportes() throws SQLException {
        System.out.println("\n=== REPORTE DE CIERRE DEL DÍA ===");
        
        // Reporte de ventas totales
        double totalVentas = calcularTotalVentas();
        System.out.printf("Total de ventas del día: S/.%,.2f%n", totalVentas);
        
        // Reporte de notas no pagadas
        List<String> notasNoPagadas = obtenerResumenNotasNoPagadas();
        System.out.println("\n=== NOTAS NO PAGADAS ===");
        notasNoPagadas.forEach(System.out::println);
        
        // Reporte de productos más vendidos
        List<String> productosMasVendidos = itemPedidoDAO.obtenerReporteVentasPorProducto();
        System.out.println("\n=== PRODUCTOS MÁS VENDIDOS ===");
        productosMasVendidos.forEach(System.out::println);
        
        // Reporte de ventas por mozo
        List<String> ventasPorMozo = notaPagoDAO.obtenerReporteVentasPorMozo();
        System.out.println("\n=== VENTAS POR MOZO ===");
        ventasPorMozo.forEach(System.out::println);
    }

    /**
     * Calcula el total de ventas del día (notas pagadas)
     * @return Total de ventas en soles
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private double calcularTotalVentas() throws SQLException {
        String sql = "SELECT SUM(monto_total) as total FROM notas_pago " +
                     "WHERE estado = ? AND DATE(fecha_hora) = CURRENT_DATE";
        
        try (var conn = DatabaseConnection.getConnection();
             var stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, NotaPagoDAO.ESTADO_PAGADO);
            
            try (var rs = stmt.executeQuery()) {
                return rs.next() ? rs.getDouble("total") : 0.0;
            }
        }
    }

    /**
     * Obtiene un resumen de las notas no pagadas
     * @return Lista de strings con el resumen de notas no pagadas
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private List<String> obtenerResumenNotasNoPagadas() throws SQLException {
        String sql = "SELECT id_nota, usuario_mozo, monto_total " +
                     "FROM notas_pago " +
                     "WHERE estado = ? AND DATE(fecha_hora) = CURRENT_DATE";
        
        List<String> resumen = new ArrayList<>();
        
        try (var conn = DatabaseConnection.getConnection();
             var stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, NotaPagoDAO.ESTADO_NO_PAGADO);
            
            try (var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resumen.add(String.format("Nota #%d - Mozo: %s - Monto: S/.%,.2f",
                            rs.getInt("id_nota"),
                            rs.getString("usuario_mozo"),
                            rs.getDouble("monto_total")));
                }
            }
        }
        return resumen;
    }
}