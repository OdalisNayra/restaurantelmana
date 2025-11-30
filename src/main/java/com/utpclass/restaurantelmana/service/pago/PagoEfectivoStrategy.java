package com.utpclass.restaurantelmana.service.pago;

public class PagoEfectivoStrategy implements MetodoPagoStrategy {

    @Override
    public double calcularTotal(double montoBase) {
        // Sin recargos ni descuentos
        return montoBase;
    }

    @Override
    public String getDescripcion() {
        return "Pago en efectivo (sin recargos ni descuentos)";
    }
}
