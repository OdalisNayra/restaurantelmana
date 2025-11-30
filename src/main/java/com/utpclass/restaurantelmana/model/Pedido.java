package com.utpclass.restaurantelmana.model;

import java.util.Date;
import java.util.List;

public class Pedido {
    private int idPedido;
    private int numeroMesa;
    private String usuarioMozo;
    private Date fechaHora;
    private String estado;

    // Constructor vacío
    public Pedido() {
    }

    // Constructor con parámetros
    public Pedido(int idPedido, int numeroMesa, String usuarioMozo, Date fechaHora, String estado) {
        this.idPedido = idPedido;
        this.numeroMesa = numeroMesa;
        this.usuarioMozo = usuarioMozo;
        this.fechaHora = fechaHora;
        this.estado = estado;
    }

    // Getters y Setters
    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public String getUsuarioMozo() {
        return usuarioMozo;
    }

    public void setUsuarioMozo(String usuarioMozo) {
        this.usuarioMozo = usuarioMozo;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setItems(List<ItemPedido> items) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}