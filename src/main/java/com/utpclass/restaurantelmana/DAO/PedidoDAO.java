package com.utpclass.restaurantelmana.DAO;

import com.utpclass.restaurantelmana.model.Pedido;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {
    // Constantes para estados de pedido
    public static final String ESTADO_ACTIVO = "activo";
    public static final String ESTADO_CERRADO = "cerrado";
    
    /**
     * Crea un nuevo pedido en la base de datos
     * @param conn Conexión a la base de datos
     * @param pedido Objeto Pedido con los datos a insertar
     * @return ID del pedido creado
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public int crearPedido(Connection conn, Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedidos (numero_mesa, usuario_mozo, estado) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, pedido.getNumeroMesa());
            stmt.setString(2, pedido.getUsuarioMozo());
            stmt.setString(3, pedido.getEstado());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID generado para el pedido");
            }
        }
    }

    /**
     * Obtiene todos los pedidos activos asociados a un mozo específico
     * @param usuarioMozo Identificador del mozo
     * @return Lista de pedidos activos del mozo
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<Pedido> obtenerPedidosActivosPorMozo(String usuarioMozo) throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT * FROM pedidos WHERE usuario_mozo = ? AND estado = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuarioMozo);
            stmt.setString(2, ESTADO_ACTIVO);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(mapearPedido(rs));
                }
            }
        }
        return pedidos;
    }

    /**
     * Obtiene todos los pedidos con estado activo
     * @return Lista de pedidos pendientes
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<Pedido> obtenerPedidosPendientes() throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT * FROM pedidos WHERE estado = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_ACTIVO);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(mapearPedido(rs));
                }
            }
        }
        return pedidos;
    }

    /**
     * Actualiza el estado de un pedido específico
     * @param idPedido ID del pedido a actualizar
     * @param nuevoEstado Nuevo estado para el pedido
     * @return true si la actualización fue exitosa, false si no se afectaron filas
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public boolean actualizarEstadoPedido(int idPedido, String nuevoEstado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE id_pedido = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoEstado);
            stmt.setInt(2, idPedido);
            
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Cierra todos los pedidos activos del día actual
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void cerrarPedidosDelDia() throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE estado = ? AND DATE(fecha_hora) = CURRENT_DATE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, ESTADO_CERRADO);
            stmt.setString(2, ESTADO_ACTIVO);
            
            stmt.executeUpdate();
        }
    }

    /**
     * Mapea un ResultSet a un objeto Pedido
     * @param rs ResultSet con los datos del pedido
     * @return Objeto Pedido mapeado
     * @throws SQLException Si ocurre un error al acceder a los datos
     */
    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        return new Pedido(
            rs.getInt("id_pedido"),
            rs.getInt("numero_mesa"),
            rs.getString("usuario_mozo"),
            rs.getTimestamp("fecha_hora"),
            rs.getString("estado")
        );
    }

    public Pedido obtenerPedidoPorId(int idPedido) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Pedido obtenerPedidoPorId(Connection conn, int idPedido) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void actualizarEstadoPedido(Connection conn, int idPedido, String completado) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}