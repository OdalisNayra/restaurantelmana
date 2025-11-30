package com.utpclass.restaurantelmana.service.pago;

public class PagoTarjetaStrategy implements MetodoPagoStrategy {

    private static final double RECARGO_TARJETA = 0.05; // 5% de recargo

    @Override
    public double calcularTotal(double montoBase) {
        return montoBase * (1 + RECARGO_TARJETA);
    }

    @Override
    public String getDescripcion() {
        return "Pago con tarjeta (+5% de recargo)";
    }
}
