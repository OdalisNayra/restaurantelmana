package com.utpclass.restaurantelmana.model;

public class Usuario {
    private String usuario;
    private String contrasena;
    private String nombreCompleto;
    private String tipoUsuario;
    private String estado;

    // Constructor vacío (necesario para JPA, JDBC, etc.)
    public Usuario() {
    }

    // Constructor con parámetros (para crear objetos con datos iniciales)
    public Usuario(String usuario, String contrasena, String nombreCompleto, String tipoUsuario, String estado) {
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.nombreCompleto = nombreCompleto;
        this.tipoUsuario = tipoUsuario;
        this.estado = estado;
    }

    // Getters y Setters (para acceder y modificar los atributos)
    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}