package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.model.*;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class CocinaService {
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Muestra todos los pedidos pendientes con sus items en estado pendiente
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void verPedidosPendientes() throws SQLException {
        List<Pedido> pedidos = pedidoDAO.obtenerPedidosPendientes();
        
        if (pedidos.isEmpty()) {
            System.out.println("\nNo hay pedidos pendientes");
            return;
        }

        System.out.println("\n=== PEDIDOS PENDIENTES ===");
        for (Pedido pedido : pedidos) {
            imprimirDetallePedido(pedido);
        }
    }

    /**
     * Marca un pedido completo como preparado cambiando el estado de sus items
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void marcarPedidoPreparado() throws SQLException {
        List<Pedido> pedidos = pedidoDAO.obtenerPedidosPendientes();
        
        if (pedidos.isEmpty()) {
            System.out.println("\nNo hay pedidos pendientes");
            return;
        }

        System.out.println("\n=== MARCAR PEDIDO PREPARADO ===");
        listarPedidosConIndice(pedidos);

        System.out.print("\nSeleccione pedido (0 para cancelar): ");
        int seleccion = scanner.nextInt();
        scanner.nextLine();

        if (seleccion > 0 && seleccion <= pedidos.size()) {
            procesarMarcadoPreparado(pedidos.get(seleccion - 1));
        }
    }

    /**
     * Imprime el detalle de un pedido con sus items pendientes
     * @param pedido El pedido a mostrar
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private void imprimirDetallePedido(Pedido pedido) throws SQLException {
        System.out.printf("\nPedido #%d | Mesa: %d | Mozo: %s%n",
                pedido.getIdPedido(), pedido.getNumeroMesa(), pedido.getUsuarioMozo());
        
        List<ItemPedido> items = obtenerItemsPendientes(pedido.getIdPedido());
        
        if (items.isEmpty()) {
            System.out.println("(Todos los items de este pedido han sido preparados)");
            return;
        }

        for (ItemPedido item : items) {
            System.out.printf("- Item #%d: %d unidades (ID Producto: %d)%n",
                    item.getIdItem(), item.getCantidad(), item.getIdProducto());
        }
    }

    /**
     * Lista los pedidos con un índice numérico para selección
     * @param pedidos Lista de pedidos a mostrar
     */
    private void listarPedidosConIndice(List<Pedido> pedidos) {
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido p = pedidos.get(i);
            System.out.printf("%d. Pedido #%d - Mesa %d%n", i + 1, p.getIdPedido(), p.getNumeroMesa());
        }
    }

    /**
     * Procesa el marcado de un pedido como preparado
     * @param pedido El pedido a marcar como preparado
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private void procesarMarcadoPreparado(Pedido pedido) throws SQLException {
        List<ItemPedido> items = obtenerItemsPendientes(pedido.getIdPedido());
        
        if (items.isEmpty()) {
            System.out.println("Este pedido no tiene items pendientes");
            return;
        }

        System.out.println("\nItems pendientes del pedido:");
        items.forEach(item -> System.out.printf("- Item #%d%n", item.getIdItem()));

        System.out.print("¿Marcar todos los items como preparados? (s/n): ");
        String confirmacion = scanner.nextLine();

        if (confirmacion.equalsIgnoreCase("s")) {
            actualizarItemsAPreparados(items);
            System.out.println("Pedido marcado como preparado");
        }
    }

    /**
     * Obtiene los items pendientes de un pedido
     * @param idPedido ID del pedido
     * @return Lista de items pendientes
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private List<ItemPedido> obtenerItemsPendientes(int idPedido) throws SQLException {
        return itemPedidoDAO.obtenerItemsPorPedido(idPedido).stream()
                .filter(i -> i.getEstado().equals(ItemPedidoDAO.ESTADO_PENDIENTE))
                .collect(Collectors.toList());
    }

    /**
     * Actualiza el estado de los items a "entregado"
     * @param items Lista de items a actualizar
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private void actualizarItemsAPreparados(List<ItemPedido> items) throws SQLException {
        for (ItemPedido item : items) {
            item.setEstado(ItemPedidoDAO.ESTADO_ENTREGADO);
            itemPedidoDAO.actualizarItem(item);
        }
    }
}