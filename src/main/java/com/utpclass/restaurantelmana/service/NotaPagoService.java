package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.model.*;
import com.utpclass.restaurantelmana.service.pago.MetodoPagoStrategy;
import com.utpclass.restaurantelmana.service.pago.PagoEfectivoStrategy;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class NotaPagoService {
    private final NotaPagoDAO notaPagoDAO = new NotaPagoDAO();
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();

    // === PATRÓN STRATEGY: método de pago ===
    private MetodoPagoStrategy metodoPagoStrategy = new PagoEfectivoStrategy();

    /**
     * Configura la estrategia de método de pago a utilizar
     * @param metodoPagoStrategy Implementación concreta del método de pago
     */
    public void setMetodoPagoStrategy(MetodoPagoStrategy metodoPagoStrategy) {
        if (metodoPagoStrategy == null) {
            throw new IllegalArgumentException("El método de pago no puede ser nulo");
        }
        this.metodoPagoStrategy = metodoPagoStrategy;
    }

    /**
     * Genera una nueva nota de pago para los items especificados
     * @param idsItems Lista de IDs de items a incluir en la nota
     * @param usuarioMozo Usuario mozo que genera la nota
     * @return ID de la nota de pago generada
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     * @throws IllegalArgumentException Si algún item no es válido o no está entregado
     */
    public int generarNotaDePago(List<Integer> idsItems, String usuarioMozo) 
            throws SQLException, IllegalArgumentException {
        
        // 1. Calcular monto base (suma de los items)
        double montoBase = calcularMontoBase(idsItems);

        // 2. Aplicar estrategia de método de pago
        double montoTotal = metodoPagoStrategy.calcularTotal(montoBase);
        
        // 3. Crear nota de pago
        NotaPago nota = crearNotaPago(montoTotal, usuarioMozo);
        int idNota = notaPagoDAO.crearNotaPago(nota);
        
        // 4. Asociar items a la nota
        notaPagoDAO.asociarItemsANota(idNota, idsItems);

        return idNota;
    }

    /**
     * Calcula el monto base (sin recargos ni descuentos) para los items especificados
     * @param idsItems Lista de IDs de items
     * @return Monto base calculado
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     * @throws IllegalArgumentException Si algún item no es válido o no está entregado
     */
    private double calcularMontoBase(List<Integer> idsItems) throws SQLException, IllegalArgumentException {
        double montoTotal = 0;
        
        for (int idItem : idsItems) {
            ItemPedido item = itemPedidoDAO.obtenerItemPorId(idItem);
            
            if (item == null || !item.getEstado().equals(ItemPedidoDAO.ESTADO_ENTREGADO)) {
                throw new IllegalArgumentException("Item no válido o no entregado: " + idItem);
            }
            
            montoTotal += item.getPrecioUnitario() * item.getCantidad();
        }
        
        return montoTotal;
    }

    /**
     * Crea un objeto NotaPago con los datos proporcionados
     * @param montoTotal Monto total de la nota
     * @param usuarioMozo Usuario mozo que genera la nota
     * @return Objeto NotaPago configurado
     */
    private NotaPago crearNotaPago(double montoTotal, String usuarioMozo) {
        NotaPago nota = new NotaPago();
        nota.setMontoTotal(montoTotal);
        nota.setEstado(NotaPagoDAO.ESTADO_PENDIENTE);
        nota.setUsuarioMozo(usuarioMozo);
        nota.setFechaHora(new java.sql.Timestamp(System.currentTimeMillis()));
        return nota;
    }

    /**
     * Registra el pago de una nota cambiando su estado a "pagado"
     * @param idNota ID de la nota a marcar como pagada
     * @return true si la actualización fue exitosa, false en caso contrario
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public boolean registrarPago(int idNota) throws SQLException {
        return notaPagoDAO.actualizarEstadoNota(idNota, NotaPagoDAO.ESTADO_PAGADO);
    }

    /**
     * Obtiene el detalle completo de una nota de pago
     * @param idNota ID de la nota a consultar
     * @return Objeto NotaPago con su detalle
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public NotaPago obtenerDetalleNota(int idNota) throws SQLException {
        NotaPago nota = notaPagoDAO.obtenerNotaPorId(idNota);
        if (nota != null) {
            List<ItemPedido> items = itemPedidoDAO.obtenerItemsPorNotaPago(idNota);
            nota.setItems(items);
        }
        return nota;
    }

    /**
     * Genera un resumen de notas pendientes de pago
     * @return Lista de strings con el resumen de notas pendientes
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<String> obtenerResumenNotasPendientes() throws SQLException {
        List<NotaPago> notas = notaPagoDAO.obtenerNotasPendientes();
        return notas.stream()
                .map(n -> String.format("Nota #%d - Mesa: %s - Total: S/%.2f", 
                    n.getIdNota(), n.getUsuarioMozo(), n.getMontoTotal()))
                .collect(Collectors.toList());
    }
}
