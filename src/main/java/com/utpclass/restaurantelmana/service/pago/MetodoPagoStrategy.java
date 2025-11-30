package com.utpclass.restaurantelmana.service.pago;

public interface MetodoPagoStrategy {

    /**
     * Calcula el monto final aplicando recargos o descuentos
     * sobre el monto base de la nota.
     * @param montoBase Suma de los items consumidos
     * @return Monto final a cobrar
     */
    double calcularTotal(double montoBase);

    /**
     * Devuelve una descripcion del metodo de pago.
     */
    String getDescripcion();
}
