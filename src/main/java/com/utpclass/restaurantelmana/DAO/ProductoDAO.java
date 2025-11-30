package com.utpclass.restaurantelmana.DAO;

import com.utpclass.restaurantelmana.model.Producto;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private static final String TABLE_NAME = "productos";
    
    /**
     * Obtiene todos los productos disponibles (stock > 0 y disponible = true)
     * @return 
     * @throws java.sql.SQLException
     */
    public List<Producto> obtenerProductosDisponibles() throws SQLException {
        String sql = String.format(
            "SELECT * FROM %s WHERE stock > 0 AND disponible = true ORDER BY nombre", 
            TABLE_NAME);
        
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }
    
    /**
     * Obtiene productos disponibles filtrados por tipo
     * @param tipo
     * @return 
     * @throws java.sql.SQLException
     */
    public List<Producto> obtenerProductosDisponiblesPorTipo(String tipo) throws SQLException {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipo de producto no puede estar vacío");
        }
        
        String sql = String.format(
            "SELECT * FROM %s WHERE stock > 0 AND disponible = true AND tipo = ? ORDER BY nombre", 
            TABLE_NAME);
        
        List<Producto> productos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tipo.trim());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        }
        return productos;
    }
    
    /**
     * Obtiene un producto por su ID (versión para uso externo)
     * @param idProducto
     * @return 
     * @throws java.sql.SQLException
     */
    public Producto obtenerProductoPorId(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("ID de producto inválido");
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            return obtenerProductoPorId(conn, idProducto);
        }
    }
    
    /**
     * Obtiene un producto por su ID (versión para uso interno con transacciones)
     * @param conn
     * @param idProducto
     * @return 
     * @throws java.sql.SQLException
     */
    public Producto obtenerProductoPorId(Connection conn, int idProducto) throws SQLException {
        String sql = String.format("SELECT * FROM %s WHERE id_producto = ?", TABLE_NAME);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapearProducto(rs) : null;
            }
        }
    }
    
    /**
     * Agrega un nuevo producto a la base de datos
     * @param producto
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean agregarProducto(Producto producto) throws SQLException {
        validarProducto(producto);
        
        String sql = String.format(
            "INSERT INTO %s (nombre, descripcion, precio, stock, tipo, disponible) VALUES (?, ?, ?, ?, ?, ?)", 
            TABLE_NAME);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            prepararStatementParaProducto(stmt, producto);
            
            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        producto.setIdProducto(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }
    
    /**
     * Actualiza completamente un producto existente
     * @param producto
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean actualizarProducto(Producto producto) throws SQLException {
        validarProducto(producto);
        
        String sql = String.format(
            "UPDATE %s SET nombre=?, descripcion=?, precio=?, stock=?, tipo=?, disponible=? WHERE id_producto=?", 
            TABLE_NAME);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            prepararStatementParaProducto(stmt, producto);
            stmt.setInt(7, producto.getIdProducto());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Actualiza solo el stock de un producto (versión para uso externo)
     * @param idProducto
     * @param nuevoStock
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean actualizarStock(int idProducto, int nuevoStock) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("ID de producto inválido");
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            return actualizarStock(conn, idProducto, nuevoStock);
        }
    }
    
    /**
     * Actualiza solo el stock de un producto (versión para transacciones)
     * @param conn
     * @param idProducto
     * @param nuevoStock
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean actualizarStock(Connection conn, int idProducto, int nuevoStock) throws SQLException {
        String sql = String.format("UPDATE %s SET stock = ? WHERE id_producto = ?", TABLE_NAME);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, nuevoStock);
            stmt.setInt(2, idProducto);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Actualiza un producto dentro de una transacción existente
     * @param conn
     * @param producto
     * @throws java.sql.SQLException
     */
    public void actualizarProducto(Connection conn, Producto producto) throws SQLException {
        validarProducto(producto);
        
        String sql = String.format(
            "UPDATE %s SET stock = ? WHERE id_producto = ?", 
            TABLE_NAME);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, producto.getStock());
            stmt.setInt(2, producto.getIdProducto());
            stmt.executeUpdate();
        }
    }
    
    // Métodos auxiliares privados
    
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt("id_producto"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getDouble("precio"),
            rs.getInt("stock"),
            rs.getString("tipo"),
            rs.getBoolean("disponible")
        );
    }
    
    private void prepararStatementParaProducto(PreparedStatement stmt, Producto producto) throws SQLException {
        stmt.setString(1, producto.getNombre().trim());
        stmt.setString(2, producto.getDescripcion().trim());
        stmt.setDouble(3, producto.getPrecio());
        stmt.setInt(4, producto.getStock());
        stmt.setString(5, producto.getTipo().trim());
        stmt.setBoolean(6, producto.isDisponible());
    }
    
    private void validarProducto(Producto producto) {
        if (producto == null || 
            producto.getNombre() == null || producto.getNombre().trim().isEmpty() ||
            producto.getDescripcion() == null || 
            producto.getPrecio() < 0 ||
            producto.getStock() < 0 ||
            producto.getTipo() == null || producto.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("Datos de producto incompletos o inválidos");
        }
    }
}
