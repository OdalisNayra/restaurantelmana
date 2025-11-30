package com.utpclass.restaurantelmana.DAO;

import com.utpclass.restaurantelmana.model.NotaPago;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.utpclass.restaurantelmana.model.ItemPedido;

public class NotaPagoDAO {
    // Constantes para estados de nota de pago
    public static final String ESTADO_PENDIENTE = "pendiente";
    public static final String ESTADO_PAGADO = "pagado";
    public static final String ESTADO_NO_PAGADO = "no_pagado";
    
    /**
     * Crea una nueva nota de pago en la base de datos
     * @param nota Objeto NotaPago con los datos a insertar
     * @return ID de la nota generada, -1 si falla
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public int crearNotaPago(NotaPago nota) throws SQLException {
        String sql = "INSERT INTO notas_pago (monto_total, estado, usuario_mozo) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setDouble(1, nota.getMontoTotal());
            stmt.setString(2, nota.getEstado());
            stmt.setString(3, nota.getUsuarioMozo());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID generado para la nota de pago");
            }
        }
    }

    /**
     * Obtiene todas las notas de pago con estado pendiente
     * @return Lista de notas de pago pendientes
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<NotaPago> obtenerNotasPendientes() throws SQLException {
        List<NotaPago> notas = new ArrayList<>();
        String sql = "SELECT * FROM notas_pago WHERE estado = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_PENDIENTE);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notas.add(mapearNotaPago(rs));
                }
            }
        }
        return notas;
    }

    /**
     * Asocia items de pedido a una nota de pago
     * @param idNota ID de la nota de pago
     * @param idsItems Lista de IDs de items a asociar
     * @return true si todos los items fueron asociados correctamente
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public boolean asociarItemsANota(int idNota, List<Integer> idsItems) throws SQLException {
        String sql = "INSERT INTO nota_pago_items (id_nota, id_item) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            for (int idItem : idsItems) {
                stmt.setInt(1, idNota);
                stmt.setInt(2, idItem);
                stmt.addBatch();
            }
            
            int[] resultados = stmt.executeBatch();
            return resultados.length == idsItems.size();
        }
    }

    /**
     * Obtiene notas de pago pendientes con información extendida del mozo
     * @return Lista de notas de pago pendientes con nombre del mozo
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<NotaPago> obtenerNotasPagoPendientes() throws SQLException {
        List<NotaPago> notas = new ArrayList<>();
        String sql = "SELECT np.*, u.nombre_completo AS nombre_mozo " +
                     "FROM notas_pago np " +
                     "JOIN usuarios u ON np.usuario_mozo = u.usuario " +
                     "WHERE np.estado = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_PENDIENTE);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    NotaPago nota = mapearNotaPago(rs);
                    nota.setUsuarioMozo(rs.getString("nombre_mozo")); // Usar nombre completo
                    notas.add(nota);
                }
            }
        }
        return notas;
    }

    /**
     * Obtiene los items asociados a una nota de pago
     * @param idNota ID de la nota de pago
     * @return Lista de items de pedido asociados
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<ItemPedido> obtenerItemsPorNotaPago(int idNota) throws SQLException {
        List<ItemPedido> items = new ArrayList<>();
        String sql = "SELECT ip.*, p.nombre AS nombre_producto " +
                     "FROM nota_pago_items npi " +
                     "JOIN items_pedido ip ON npi.id_item = ip.id_item " +
                     "JOIN productos p ON ip.id_producto = p.id_producto " +
                     "WHERE npi.id_nota = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idNota);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapearItemPedido(rs));
                }
            }
        }
        return items;
    }

    /**
     * Actualiza el estado de una nota de pago
     * @param idNota ID de la nota a actualizar
     * @param nuevoEstado Nuevo estado para la nota
     * @return true si la actualización fue exitosa
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public boolean actualizarEstadoNota(int idNota, String nuevoEstado) throws SQLException {
        String sql = "UPDATE notas_pago SET estado = ? WHERE id_nota = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, idNota);
            
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza notas pendientes a no pagadas al final del día
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void actualizarNotasPendientesANoPagadas() throws SQLException {
        String sql = "UPDATE notas_pago SET estado = ? WHERE estado = ? AND DATE(fecha_hora) = CURRENT_DATE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_NO_PAGADO);
            stmt.setString(2, ESTADO_PENDIENTE);
            
            stmt.executeUpdate();
        }
    }
    
    /**
     * Genera un reporte de ventas por mozo
     * @return Lista de strings formateados con el reporte
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<String> obtenerReporteVentasPorMozo() throws SQLException {
        List<String> reporte = new ArrayList<>();
        String sql = "SELECT usuario_mozo, SUM(monto_total) as total " +
                     "FROM notas_pago WHERE estado = ? " +
                     "GROUP BY usuario_mozo ORDER BY total DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_PAGADO);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reporte.add(String.format("Mozo: %-20s Total: S/.%8.2f", 
                        rs.getString("usuario_mozo"), 
                        rs.getDouble("total")));
                }
            }
        }
        return reporte;
    }

    /**
     * Mapea un ResultSet a un objeto NotaPago
     * @param rs ResultSet con los datos de la nota
     * @return Objeto NotaPago mapeado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    private NotaPago mapearNotaPago(ResultSet rs) throws SQLException {
        return new NotaPago(
            rs.getInt("id_nota"),
            rs.getTimestamp("fecha_hora"),
            rs.getDouble("monto_total"),
            rs.getString("estado"),
            rs.getString("usuario_mozo")
        );
    }

    /**
     * Mapea un ResultSet a un objeto ItemPedido
     * @param rs ResultSet con los datos del item
     * @return Objeto ItemPedido mapeado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    private ItemPedido mapearItemPedido(ResultSet rs) throws SQLException {
        ItemPedido item = new ItemPedido(
            rs.getInt("id_item"),
            rs.getInt("id_pedido"),
            rs.getInt("id_producto"),
            rs.getInt("cantidad"),
            rs.getDouble("precio_unitario"),
            rs.getString("estado")
        );
        // Si ItemPedido tiene campo para nombre de producto:
        // item.setNombreProducto(rs.getString("nombre_producto"));
        return item;
    }

    public NotaPago obtenerNotaPorId(int idNota) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public int crearNotaPago(Connection conn, NotaPago nota) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void asociarItemsANota(Connection conn, int idNota, List<Integer> idsItems) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}