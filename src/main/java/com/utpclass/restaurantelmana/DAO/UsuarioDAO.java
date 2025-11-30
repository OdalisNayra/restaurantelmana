package com.utpclass.restaurantelmana.DAO;

import com.utpclass.restaurantelmana.model.Usuario;
import com.utpclass.restaurantelmana.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String TABLE_NAME = "usuarios";
    
    /**
     * Valida las credenciales de un usuario
     * @param usuario
     * @param contrasena
     * @return 
     * @throws java.sql.SQLException
     */
    public Usuario validarUsuario(String usuario, String contrasena) throws SQLException {
        if (usuario == null || contrasena == null) {
            throw new IllegalArgumentException("Usuario y contraseña no pueden ser nulos");
        }
        
        String sql = String.format("SELECT * FROM %s WHERE usuario = ? AND contrasena = ? AND estado = 'activo'", TABLE_NAME);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.trim());
            stmt.setString(2, contrasena);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapearUsuario(rs) : null;
            }
        }
    }
    
    /**
     * Lista todos los usuarios ordenados por tipo y nombre
     * @return 
     * @throws java.sql.SQLException
     */
    public List<Usuario> listarTodosUsuarios() throws SQLException {
        String sql = String.format("SELECT * FROM %s ORDER BY tipo_usuario, usuario", TABLE_NAME);
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        return usuarios;
    }
    
    /**
     * Crea un nuevo usuario
     * @param usuario
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean crearUsuario(Usuario usuario) throws SQLException {
        validarUsuario(usuario);
        
        String sql = String.format(
            "INSERT INTO %s (usuario, contrasena, nombre_completo, tipo_usuario, estado) VALUES (?, ?, ?, ?, ?)", 
            TABLE_NAME);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            prepararStatementParaUsuario(stmt, usuario);
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Actualiza los datos de un usuario existente
     * @param usuario
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean actualizarUsuario(Usuario usuario) throws SQLException {
    validarUsuario(usuario);
    String sql = String.format(
        "UPDATE %s SET contrasena=?, nombre_completo=?, tipo_usuario=?, estado=? WHERE usuario=?", 
        TABLE_NAME);
    
      try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) { 
        stmt.setString(1, usuario.getContrasena());
        stmt.setString(2, usuario.getNombreCompleto());
        stmt.setString(3, usuario.getTipoUsuario());
        stmt.setString(4, usuario.getEstado());
        stmt.setString(5, usuario.getUsuario());  
        return stmt.executeUpdate() > 0;
      }
    }
    
    /**
     * Cambia el estado de un usuario (activo/inactivo)
     * @param usuario
     * @param nuevoEstado
     * @return 
     * @throws java.sql.SQLException
     */
    public boolean cambiarEstadoUsuario(String usuario, String nuevoEstado) throws SQLException {
        if (usuario == null || nuevoEstado == null || !(nuevoEstado.equals("activo") || nuevoEstado.equals("inactivo"))) {
            throw new IllegalArgumentException("Parámetros inválidos");
        }
        
        String sql = String.format("UPDATE %s SET estado=? WHERE usuario=?", TABLE_NAME);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nuevoEstado);
            stmt.setString(2, usuario.trim());
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Métodos auxiliares privados
    
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getString("usuario"),
            rs.getString("contrasena"),
            rs.getString("nombre_completo"),
            rs.getString("tipo_usuario"),
            rs.getString("estado")
        );
    }
    
    private void prepararStatementParaUsuario(PreparedStatement stmt, Usuario usuario) throws SQLException {
        stmt.setString(1, usuario.getUsuario());
        stmt.setString(2, usuario.getContrasena());
        stmt.setString(3, usuario.getNombreCompleto());
        stmt.setString(4, usuario.getTipoUsuario());
        stmt.setString(5, usuario.getEstado());
    }
    
    private void validarUsuario(Usuario usuario) {
        if (usuario == null || 
            usuario.getUsuario() == null || usuario.getUsuario().trim().isEmpty() ||
            usuario.getContrasena() == null || usuario.getContrasena().isEmpty() ||
            usuario.getNombreCompleto() == null || usuario.getNombreCompleto().trim().isEmpty() ||
            usuario.getTipoUsuario() == null || usuario.getEstado() == null) {
            throw new IllegalArgumentException("Datos de usuario incompletos o inválidos");
        }
    }

    public Usuario obtenerUsuarioPorId(String usuario) throws SQLException {
    String sql = String.format("SELECT * FROM %s WHERE usuario = ?", TABLE_NAME);
     try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, usuario.trim());
        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? mapearUsuario(rs) : null;
        }
     }
    }
}