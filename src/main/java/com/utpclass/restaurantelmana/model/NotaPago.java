package com.utpclass.restaurantelmana.model;

import java.util.Date;
import java.util.List;

public class NotaPago {
    private int idNota;
    private Date fechaHora;
    private double montoTotal;
    private String estado;
    private String usuarioMozo;

    // Constructor vacío
    public NotaPago() {
    }

    // Constructor con parámetros
    public NotaPago(int idNota, Date fechaHora, double montoTotal, String estado, String usuarioMozo) {
        this.idNota = idNota;
        this.fechaHora = fechaHora;
        this.montoTotal = montoTotal;
        this.estado = estado;
        this.usuarioMozo = usuarioMozo;
    }

    // Getters y Setters
    public int getIdNota() {
        return idNota;
    }

    public void setIdNota(int idNota) {
        this.idNota = idNota;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getUsuarioMozo() {
        return usuarioMozo;
    }

    public void setUsuarioMozo(String usuarioMozo) {
        this.usuarioMozo = usuarioMozo;
    }

    public void setItems(List<ItemPedido> items) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}