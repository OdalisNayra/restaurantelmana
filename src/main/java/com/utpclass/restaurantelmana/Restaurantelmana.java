package com.utpclass.restaurantelmana;

import com.utpclass.restaurantelmana.DAO.UsuarioDAO;
import com.utpclass.restaurantelmana.model.Usuario;
import com.utpclass.restaurantelmana.service.*;
import java.sql.SQLException;
import java.util.HashMap;   // *** CAMBIO COMMAND
import java.util.Map;      // *** CAMBIO COMMAND
import java.util.Scanner;

public class Restaurantelmana {
    private static final Scanner scanner = new Scanner(System.in);
    private static Usuario usuarioActual;

    // *** CAMBIO COMMAND: interfaz Command para los menús
    @FunctionalInterface
    private interface MenuCommand {
        void ejecutar() throws SQLException;
    }

    public static void main(String[] args) {
        try (scanner) {
            mostrarMenuPrincipal();
        } catch (SQLException e) {
            System.err.println("Error critico en el sistema: " + e.getMessage());
        }
    }

    private static void mostrarMenuPrincipal() throws SQLException {
        while (true) {
            System.out.println("\n=== RESTAURANTE EL MANA ===");
            System.out.println("1. Iniciar sesion");
            System.out.println("2. Salir");
            System.out.print("Seleccione una opcion: ");

            int opcion = scanner.nextInt();
            scanner.nextLine(); // Limpiar buffer

            switch (opcion) {
                case 1 -> iniciarSesion();
                case 2 -> {
                    System.out.println("Saliendo del sistema...");
                    return;
                }
                default -> System.out.println("Opcion no valida");
            }
        }
    }

    private static void iniciarSesion() throws SQLException {
        System.out.println("\n=== INICIO DE SESION ===");
        System.out.print("Usuario: ");
        String username = scanner.nextLine();
        System.out.print("Contraseña: ");
        String password = scanner.nextLine();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        usuarioActual = usuarioDAO.validarUsuario(username, password);

        if (usuarioActual != null) {
            System.out.println("\nBienvenido, " + usuarioActual.getNombreCompleto());
            switch (usuarioActual.getTipoUsuario()) {
                case "administrador" -> mostrarMenuAdministrador();
                case "mozo" -> mostrarMenuMozo();
                case "cocina" -> mostrarMenuCocina();
                default -> System.out.println("Tipo de usuario no reconocido");
            }
        } else {
            System.out.println("Credenciales incorrectas");
        }
    }

    private static void mostrarMenuAdministrador() throws SQLException {
        AdministradorService administradorService = new AdministradorService();

        // *** CAMBIO COMMAND: mapa de opciones a comandos
        Map<Integer, MenuCommand> comandos = new HashMap<>();
        comandos.put(1, administradorService::menuAdministrarProductos);
        comandos.put(2, administradorService::menuAdministrarUsuarios);
        comandos.put(3, administradorService::menuCobrarNotasPago);
        comandos.put(4, administradorService::cerrarCaja);

        while (true) {
            System.out.println("\n=== MENU ADMINISTRADOR ===");
            System.out.println("1. Administrar productos");
            System.out.println("2. Administrar usuarios");
            System.out.println("3. Cobrar notas de pago");
            System.out.println("4. Cerrar caja");
            System.out.println("5. Cerrar sesion");
            System.out.print("Seleccione una opcion: ");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            if (opcion == 5) {        // mantener salida igual
                usuarioActual = null;
                return;
            }

            MenuCommand comando = comandos.get(opcion);
            if (comando != null) {
                comando.ejecutar();   // *** aquí se ejecuta el Command
            } else {
                System.out.println("Opcion no valida");
            }
        }
    }

    private static void mostrarMenuMozo() {
        MozoService mozoService = new MozoService(usuarioActual.getUsuario());

        // *** CAMBIO COMMAND: comandos del menú mozo
        Map<Integer, MenuCommand> comandos = new HashMap<>();
        comandos.put(1, mozoService::crearNuevoPedido);
        comandos.put(2, mozoService::verPedidosActivos);
        comandos.put(3, mozoService::generarNotaPago);

        while (true) {
            System.out.println("\n=== MENU MOZO ===");
            System.out.println("1. Crear nuevo pedido");
            System.out.println("2. Ver pedidos activos");
            System.out.println("3. Generar nota de pago");
            System.out.println("4. Cerrar sesion");
            System.out.print("Seleccione una opcion: ");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            if (opcion == 4) {    // salida igual que antes
                usuarioActual = null;
                return;
            }

            MenuCommand comando = comandos.get(opcion);
            if (comando != null) {
                try {
                    comando.ejecutar();   // ejecuta la opción elegida
                } catch (SQLException e) {
                    System.err.println("Error en la operacion: " + e.getMessage());
                }
            } else {
                System.out.println("Opcion no valida");
            }
        }
    }

    private static void mostrarMenuCocina() {
        CocinaService cocinaService = new CocinaService();

        // *** CAMBIO COMMAND: comandos del menú cocina
        Map<Integer, MenuCommand> comandos = new HashMap<>();
        comandos.put(1, cocinaService::verPedidosPendientes);
        comandos.put(2, cocinaService::marcarPedidoPreparado);

        while (true) {
            System.out.println("\n=== MENU COCINA ===");
            System.out.println("1. Ver pedidos pendientes");
            System.out.println("2. Marcar pedido como preparado");
            System.out.println("3. Cerrar sesion");
            System.out.print("Seleccione una opcion: ");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            if (opcion == 3) {    // salida igual que antes
                usuarioActual = null;
                return;
            }

            MenuCommand comando = comandos.get(opcion);
            if (comando != null) {
                try {
                    comando.ejecutar();
                } catch (SQLException e) {
                    System.err.println("Error en la operacion: " + e.getMessage());
                }
            } else {
                System.out.println("Opcion no valida");
            }
        }
    }
}
