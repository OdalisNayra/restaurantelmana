package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.model.*;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.*;
import java.util.List;

public class PedidoService {
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    public int crearPedidoConItems(Pedido pedido, List<ItemPedido> items) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Iniciar transacción

            // 1. Crear el pedido
            int idPedido = pedidoDAO.crearPedido(conn, pedido);
            
            // 2. Procesar cada ítem
            for (ItemPedido item : items) {
                // Verificar producto y stock
                Producto producto = productoDAO.obtenerProductoPorId(conn, item.getIdProducto());
                if (producto == null) {
                    throw new SQLException("Producto no encontrado: " + item.getIdProducto());
                }
                
                if (producto.getStock() < item.getCantidad()) {
                    throw new SQLException("Stock insuficiente para: " + producto.getNombre());
                }
                
                // 3. Agregar ítem al pedido
                item.setIdPedido(idPedido);
                item.setEstado(ItemPedidoDAO.ESTADO_PENDIENTE);
                itemPedidoDAO.agregarItem(conn, item);
                
                // 4. Actualizar stock
                int nuevoStock = producto.getStock() - item.getCantidad();
                if (!productoDAO.actualizarStock(conn, producto.getIdProducto(), nuevoStock)) {
                    throw new SQLException("Error al actualizar stock para: " + producto.getNombre());
                }
            }
            
            conn.commit(); // Confirmar transacción
            return idPedido;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Revertir en caso de error
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            throw new SQLException("Error al crear pedido: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
    }

    public Pedido obtenerPedidoConItems(int idPedido) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            Pedido pedido = pedidoDAO.obtenerPedidoPorId(conn, idPedido);
            if (pedido != null) {
                List<ItemPedido> items = itemPedidoDAO.obtenerItemsPorPedido(conn, idPedido);
                pedido.setItems(items);
            }
            return pedido;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
    }
}