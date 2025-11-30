package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.model.*;
import com.utpclass.restaurantelmana.service.pago.PagoEfectivoStrategy;
import com.utpclass.restaurantelmana.service.pago.PagoTarjetaStrategy;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class MozoService {
    private final String usuarioMozo;
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();
    private final NotaPagoService notaPagoService = new NotaPagoService();
    private final Scanner scanner = new Scanner(System.in);

    public MozoService(String usuarioMozo) {
        this.usuarioMozo = usuarioMozo;
    }

    /**
     * Crea un nuevo pedido con sus items asociados
     */
    public void crearNuevoPedido() {
        System.out.println("\n=== CREAR NUEVO PEDIDO ===");
    
        try {
            // 1. Recoger información básica del pedido
            System.out.print("Número de mesa: ");
            int numeroMesa = scanner.nextInt();
            scanner.nextLine();
        
            // 2. Recoger ítems del pedido
            List<ItemPedido> items = new ArrayList<>();
            boolean agregandoItems = true;
        
            while (agregandoItems) {
                System.out.println("\nProductos disponibles:");
                List<Producto> productos = productoDAO.obtenerProductosDisponibles();
                productos.forEach(p -> System.out.printf("%d. %-20s (Stock: %d) S/%.2f%n", 
                    p.getIdProducto(), p.getNombre(), p.getStock(), p.getPrecio()));

                System.out.print("\nSeleccione ID del producto (0 para terminar): ");
                int idProducto = scanner.nextInt();
            
                if (idProducto == 0) {
                    agregandoItems = false;
                    continue;
                }

                System.out.print("Cantidad: ");
                int cantidad = scanner.nextInt();
                scanner.nextLine();

                Producto producto = productoDAO.obtenerProductoPorId(idProducto);
                if (producto != null && producto.getStock() >= cantidad) {
                    items.add(new ItemPedido(0, 0, idProducto, cantidad, producto.getPrecio(), "pendiente"));
                    System.out.printf("Agregado: %d x %s%n", cantidad, producto.getNombre());
                } else {
                    System.out.println("¡Producto no disponible o stock insuficiente!");
                }
            }

            // 3. Crear el pedido con transacción
            if (!items.isEmpty()) {
                Pedido pedido = new Pedido(0, numeroMesa, usuarioMozo, new java.sql.Timestamp(System.currentTimeMillis()), "activo");
                PedidoService pedidoService = new PedidoService();
                int idPedido = pedidoService.crearPedidoConItems(pedido, items);
                System.out.println("\nPedido creado exitosamente. ID: " + idPedido);
            
                // Mostrar resumen
                System.out.println("\nResumen del pedido:");
                System.out.println("Mesa: " + numeroMesa);
                System.out.println("Items:");
                items.forEach((ItemPedido item) -> {
                    Producto p = null;
                    try {
                        p = productoDAO.obtenerProductoPorId(item.getIdProducto());
                    } catch (SQLException ex) {
                        Logger.getLogger(MozoService.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    System.out.printf("- %-20s x%d S/%.2f%n",
                            p != null ? p.getNombre() : "Producto",
                            item.getCantidad(),
                            item.getPrecioUnitario());
                });
            } else {
                System.out.println("No se creó el pedido (sin items válidos)");
            }
        } catch (SQLException e) {
            System.err.println("Error al crear pedido: " + e.getMessage());
        }
    }

    public void verPedidosActivos() throws SQLException {
        List<Pedido> pedidos = pedidoDAO.obtenerPedidosActivosPorMozo(usuarioMozo);
        
        if (pedidos.isEmpty()) {
            System.out.println("\nNo hay pedidos activos");
            return;
        }

        System.out.println("\n=== PEDIDOS ACTIVOS ===");
        for (Pedido p : pedidos) {
            mostrarDetallePedido(p);
        }
    }

    private void mostrarDetallePedido(Pedido pedido) throws SQLException {
        System.out.printf("\nPedido #%d | Mesa: %d | Estado: %s%n", 
                pedido.getIdPedido(), pedido.getNumeroMesa(), pedido.getEstado());
        
        List<ItemPedido> items = itemPedidoDAO.obtenerItemsPorPedido(pedido.getIdPedido());
        for (ItemPedido i : items) {
            Producto prod = productoDAO.obtenerProductoPorId(i.getIdProducto());
            String nombreProducto = (prod != null) ? prod.getNombre() : "Producto desconocido";
            System.out.printf("- %-20s x%d S/%.2f (%s)%n", 
                    nombreProducto, i.getCantidad(), i.getPrecioUnitario(), i.getEstado());
        }
    }

    /**
     * Genera una nota de pago para un pedido seleccionado
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public void generarNotaPago() throws SQLException {
        List<Pedido> pedidos = pedidoDAO.obtenerPedidosActivosPorMozo(usuarioMozo);
        
        if (pedidos.isEmpty()) {
            System.out.println("\nNo hay pedidos activos para generar nota");
            return;
        }

        System.out.println("\n=== GENERAR NOTA DE PAGO ===");
        System.out.println("Seleccione pedido para generar nota:");
        
        for (int i = 0; i < pedidos.size(); i++) {
            Pedido p = pedidos.get(i);
            System.out.printf("%d. Pedido #%d - Mesa %d%n", i + 1, p.getIdPedido(), p.getNumeroMesa());
        }

        System.out.print("\nSeleccione pedido (0 para cancelar): ");
        int seleccion = scanner.nextInt();
        scanner.nextLine();

        if (seleccion > 0 && seleccion <= pedidos.size()) {
            procesarGeneracionNota(pedidos.get(seleccion - 1));
        }
    }

    /**
     * Procesa la generación de la nota de pago para un pedido
     * @param pedido Pedido para el cual generar la nota
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    private void procesarGeneracionNota(Pedido pedido) throws SQLException {
        List<ItemPedido> items = itemPedidoDAO.obtenerItemsPorPedido(pedido.getIdPedido())
                .stream()
                .filter(i -> i.getEstado().equals(ItemPedidoDAO.ESTADO_ENTREGADO))
                .collect(Collectors.toList());

        if (items.isEmpty()) {
            System.out.println("No hay items entregados en este pedido");
            return;
        }

        List<Integer> idsItems = items.stream().map(ItemPedido::getIdItem).collect(Collectors.toList());

        // === PATRÓN STRATEGY: elección del método de pago ===
        System.out.println("\nSeleccione método de pago:");
        System.out.println("1. Efectivo");
        System.out.println("2. Tarjeta (+5% de recargo)");
        System.out.print("Opción: ");
        int opcionPago = scanner.nextInt();
        scanner.nextLine();

        switch (opcionPago) {
            case 2 -> notaPagoService.setMetodoPagoStrategy(new PagoTarjetaStrategy());
            default -> notaPagoService.setMetodoPagoStrategy(new PagoEfectivoStrategy());
        }

        int idNota = notaPagoService.generarNotaDePago(idsItems, usuarioMozo);
        System.out.printf("Nota de pago generada exitosamente. ID: %d%n", idNota);
    }
}
