package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.model.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PendientesService {
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final NotaPagoDAO notaPagoDAO = new NotaPagoDAO();
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();

    /**
     * Obtiene todos los pedidos activos del sistema
     * @return Lista de pedidos activos
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<Pedido> obtenerPedidosActivos() throws SQLException {
        return pedidoDAO.obtenerPedidosPendientes();
    }

    /**
     * Obtiene todas las notas de pago pendientes
     * @return Lista de notas de pago pendientes
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<NotaPago> obtenerNotasPagoPendientes() throws SQLException {
        return notaPagoDAO.obtenerNotasPagoPendientes();
    }

    /**
     * Obtiene los ítems pendientes de un pedido específico
     * @param idPedido ID del pedido a consultar
     * @return Lista de ítems pendientes del pedido
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<ItemPedido> obtenerItemsPendientesPorPedido(int idPedido) throws SQLException {
        return itemPedidoDAO.obtenerItemsPorPedido(idPedido).stream()
            .filter(item -> item.getEstado().equals(ItemPedidoDAO.ESTADO_PENDIENTE))
            .collect(Collectors.toList());
    }

    /**
     * Obtiene un resumen consolidado de pendientes
     * @return Lista de strings con el resumen de pendientes
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<String> obtenerResumenPendientes() throws SQLException {
        List<String> resumen = new ArrayList<>();
        
        // Procesar pedidos activos
        for (Pedido pedido : obtenerPedidosActivos()) {
            int itemsPendientes = obtenerItemsPendientesPorPedido(pedido.getIdPedido()).size();
            resumen.add(String.format("Pedido #%d - Mesa: %d - Items pendientes: %d",
                    pedido.getIdPedido(),
                    pedido.getNumeroMesa(),
                    itemsPendientes));
        }
        
        // Procesar notas pendientes
        for (NotaPago nota : obtenerNotasPagoPendientes()) {
            resumen.add(String.format("Nota #%d - Total: S/%.2f - Mozo: %s",
                    nota.getIdNota(),
                    nota.getMontoTotal(),
                    nota.getUsuarioMozo()));
        }
        
        return resumen;
    }
}