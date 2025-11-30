package com.utpclass.restaurantelmana.DAO;

import com.utpclass.restaurantelmana.model.ItemPedido;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemPedidoDAO {
    // Constantes para estados de items
    public static final String ESTADO_PENDIENTE = "pendiente";
    public static final String ESTADO_ENTREGADO = "entregado";
    public static final String ESTADO_CANCELADO = "cancelado";
    
    /**
     * Agrega un nuevo ítem a un pedido
     * @param conn Conexión a la base de datos
     * @param item Objeto ItemPedido con los datos a insertar
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void agregarItem(Connection conn, ItemPedido item) throws SQLException {
        String sql = "INSERT INTO items_pedido (id_pedido, id_producto, cantidad, precio_unitario, estado) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getIdPedido());
            stmt.setInt(2, item.getIdProducto());
            stmt.setInt(3, item.getCantidad());
            stmt.setDouble(4, item.getPrecioUnitario());
            stmt.setString(5, item.getEstado());
            
            stmt.executeUpdate();
        }
    }

    /**
     * Obtiene todos los ítems asociados a un pedido
     * @param idPedido ID del pedido
     * @return Lista de ítems del pedido
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<ItemPedido> obtenerItemsPorPedido(int idPedido) throws SQLException {
        List<ItemPedido> items = new ArrayList<>();
        String sql = "SELECT * FROM items_pedido WHERE id_pedido = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idPedido);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapearItemPedido(rs));
                }
            }
        }
        return items;
    }

    /**
     * Obtiene un ítem específico por su ID
     * @param idItem ID del ítem a buscar
     * @return Objeto ItemPedido encontrado, null si no existe
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public ItemPedido obtenerItemPorId(int idItem) throws SQLException {
        String sql = "SELECT * FROM items_pedido WHERE id_item = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idItem);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearItemPedido(rs);
                }
            }
        }
        return null;
    }
     
    /**
     * Genera un reporte de ventas por producto
     * @return Lista de strings formateados con el reporte
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<String> obtenerReporteVentasPorProducto() throws SQLException {
        List<String> reporte = new ArrayList<>();
        String sql = "SELECT p.nombre, SUM(ip.cantidad) as unidades, " +
                     "SUM(ip.precio_unitario * ip.cantidad) as total " +
                     "FROM items_pedido ip JOIN productos p ON ip.id_producto = p.id_producto " +
                     "WHERE ip.estado = ? " +
                     "GROUP BY p.nombre ORDER BY total DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_ENTREGADO);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reporte.add(String.format("Producto: %-30s Unidades: %3d  Total: S/.%8.2f", 
                        rs.getString("nombre"), 
                        rs.getInt("unidades"),
                        rs.getDouble("total")));
                }
            }
        }
        return reporte;
    }

    /**
     * Actualiza un ítem de pedido en la base de datos
     * @param item Objeto ItemPedido con los datos actualizados
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     * @throws UnsupportedOperationException Si la operación no está implementada
     */
    public void actualizarItem(ItemPedido item) throws SQLException, UnsupportedOperationException {
        String sql = "UPDATE items_pedido SET id_pedido = ?, id_producto = ?, cantidad = ?, " +
                     "precio_unitario = ?, estado = ? WHERE id_item = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, item.getIdPedido());
            stmt.setInt(2, item.getIdProducto());
            stmt.setInt(3, item.getCantidad());
            stmt.setDouble(4, item.getPrecioUnitario());
            stmt.setString(5, item.getEstado());
            stmt.setInt(6, item.getIdItem());
            
            stmt.executeUpdate();
        }
    }

    /**
     * Mapea un ResultSet a un objeto ItemPedido
     * @param rs ResultSet con los datos del ítem
     * @return Objeto ItemPedido mapeado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    private ItemPedido mapearItemPedido(ResultSet rs) throws SQLException {
        return new ItemPedido(
            rs.getInt("id_item"),
            rs.getInt("id_pedido"),
            rs.getInt("id_producto"),
            rs.getInt("cantidad"),
            rs.getDouble("precio_unitario"),
            rs.getString("estado")
        );
    }

    public List<ItemPedido> obtenerItemsPorNotaPago(int idNota) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public List<ItemPedido> obtenerItemsPorPedido(Connection conn, int idPedido) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}