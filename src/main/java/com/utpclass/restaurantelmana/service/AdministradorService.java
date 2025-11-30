package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.*;
import com.utpclass.restaurantelmana.model.*;
import java.sql.SQLException;
import java.util.*;

public class AdministradorService {
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final NotaPagoDAO notaPagoDAO = new NotaPagoDAO();
    private final CierreDiaService cierreDiaService = new CierreDiaService();
    private final Scanner scanner = new Scanner(System.in);

    public void menuAdministrarProductos() {
        while (true) {
            System.out.println("\n=== ADMINISTRAR PRODUCTOS ===");
            System.out.println("1. Listar productos");
            System.out.println("2. Agregar producto");
            System.out.println("3. Actualizar producto");
            System.out.println("4. Cambiar disponibilidad");
            System.out.println("5. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1 -> listarProductos();
                case 2 -> agregarProducto();
                case 3 -> actualizarProducto();
                case 4 -> cambiarDisponibilidad();
                case 5 -> { return; }
                default -> System.out.println("Opción no válida");
            }
        }
    }

    private void listarProductos() {
        try {
            List<Producto> productos = productoDAO.obtenerProductosDisponibles();
            System.out.println("\n=== LISTA DE PRODUCTOS ===");
            productos.forEach(p -> {
                System.out.printf("ID: %d | Nombre: %-20s | Precio: S/%.2f | Stock: %d | Tipo: %s%n",
                        p.getIdProducto(), p.getNombre(), p.getPrecio(), p.getStock(), p.getTipo());
            });
        } catch (SQLException e) {
            System.out.println("Error al listar productos: " + e.getMessage());
        }
    }

    private void agregarProducto() {
        System.out.println("\n=== AGREGAR PRODUCTO ===");
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();
        System.out.print("Precio: ");
        double precio = scanner.nextDouble();
        System.out.print("Stock inicial: ");
        int stock = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Tipo (entrada/plato_principal/bebida/etc.): ");
        String tipo = scanner.nextLine();

        Producto producto = new Producto(0, nombre, descripcion, precio, stock, tipo, true);
        
        try {
            boolean exito = productoDAO.agregarProducto(producto);
            if (exito) {
                System.out.println("Producto agregado exitosamente.");
            } else {
                System.out.println("No se pudo agregar el producto.");
            }
        } catch (SQLException e) {
            System.out.println("Error al agregar producto: " + e.getMessage());
        }
    }

    private void actualizarProducto() {
        System.out.println("\n=== ACTUALIZAR PRODUCTO ===");
        System.out.print("Ingrese ID del producto a actualizar: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        try {
            Producto producto = productoDAO.obtenerProductoPorId(id);
            if (producto == null) {
                System.out.println("Producto no encontrado");
                return;
            }

            System.out.printf("Nombre actual: %s. Nuevo nombre (Enter para mantener): ", producto.getNombre());
            String nombre = scanner.nextLine();
            if (!nombre.isEmpty()) producto.setNombre(nombre);

            System.out.printf("Descripción actual: %s. Nueva descripción (Enter para mantener): ", producto.getDescripcion());
            String descripcion = scanner.nextLine();
            if (!descripcion.isEmpty()) producto.setDescripcion(descripcion);

            System.out.printf("Precio actual: %.2f. Nuevo precio (0 para mantener): ", producto.getPrecio());
            double precio = scanner.nextDouble();
            if (precio > 0) producto.setPrecio(precio);

            System.out.printf("Stock actual: %d. Nuevo stock (-1 para mantener): ", producto.getStock());
            int stock = scanner.nextInt();
            if (stock >= 0) producto.setStock(stock);
            scanner.nextLine();

            if (productoDAO.actualizarProducto(producto)) {
                System.out.println("Producto actualizado exitosamente");
            } else {
                System.out.println("Error al actualizar producto");
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar producto: " + e.getMessage());
        }
    }

    private void cambiarDisponibilidad() {
        System.out.println("\n=== CAMBIAR DISPONIBILIDAD ===");
        System.out.print("Ingrese ID del producto: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        try {
            Producto producto = productoDAO.obtenerProductoPorId(id);
            if (producto == null) {
                System.out.println("Producto no encontrado");
                return;
            }

            producto.setDisponible(!producto.isDisponible());
            if (productoDAO.actualizarProducto(producto)) {
                System.out.printf("Producto %s ahora está %s%n",
                        producto.getNombre(), producto.isDisponible() ? "disponible" : "no disponible");
            } else {
                System.out.println("Error al actualizar producto");
            }
        } catch (SQLException e) {
            System.out.println("Error al cambiar disponibilidad: " + e.getMessage());
        }
    }

    public void menuAdministrarUsuarios() {
        while (true) {
            System.out.println("\n=== ADMINISTRAR USUARIOS ===");
            System.out.println("1. Listar usuarios");
            System.out.println("2. Crear usuario");
            System.out.println("3. Cambiar estado de usuario");
            System.out.println("4. Actualizar usuario");
            System.out.println("5. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1 -> listarUsuarios();
                case 2 -> crearUsuario();
                case 3 -> cambiarEstadoUsuario();
                case 4 -> actualizarUsuario();
                case 5 -> { return; }
                default -> System.out.println("Opción no válida");
            }
        }
    }

    private void listarUsuarios() {
        try {
            List<Usuario> usuarios = usuarioDAO.listarTodosUsuarios();
            
            if (usuarios.isEmpty()) {
                System.out.println("\nNo hay usuarios registrados");
                return;
            }
            
            System.out.println("\n=== LISTA DE USUARIOS ===");
            System.out.printf("%-15s %-25s %-15s %-10s%n", 
                    "USUARIO", "NOMBRE COMPLETO", "TIPO", "ESTADO");
            System.out.println("------------------------------------------------------------");
            
            for (Usuario u : usuarios) {
                System.out.printf("%-15s %-25s %-15s %-10s%n",
                        u.getUsuario(),
                        u.getNombreCompleto(),
                        u.getTipoUsuario(),
                        u.getEstado());
            }
        } catch (SQLException e) {
            System.out.println("Error al listar usuarios: " + e.getMessage());
        }
    }

    private void crearUsuario() {
        System.out.println("\n=== CREAR NUEVO USUARIO ===");
        System.out.print("Nombre de usuario: ");
        String usuario = scanner.nextLine();
        System.out.print("Contraseña: ");
        String contrasena = scanner.nextLine();
        System.out.print("Nombre completo: ");
        String nombreCompleto = scanner.nextLine();
        System.out.print("Tipo (administrador/mozo/cocina): ");
        String tipo = scanner.nextLine().toLowerCase();
        System.out.print("Estado (activo/inactivo): ");
        String estado = scanner.nextLine().toLowerCase();

        if (!tipo.matches("administrador|mozo|cocina")) {
            System.out.println("Tipo de usuario no válido");
            return;
        }
        
        if (!estado.matches("activo|inactivo")) {
            System.out.println("Estado no válido");
            return;
        }

        Usuario nuevoUsuario = new Usuario(usuario, contrasena, nombreCompleto, tipo, estado);
        
        try {
            if (usuarioDAO.crearUsuario(nuevoUsuario)) {
                System.out.println("Usuario creado exitosamente");
            } else {
                System.out.println("Error al crear usuario. ¿El nombre de usuario ya existe?");
            }
        } catch (SQLException e) {
            System.out.println("Error al crear usuario: " + e.getMessage());
        }
    }

    private void cambiarEstadoUsuario() {
        try {
            listarUsuarios();
            
            System.out.print("\nIngrese el nombre de usuario a modificar: ");
            String usuario = scanner.nextLine();
            
            System.out.print("Nuevo estado (activo/inactivo): ");
            String nuevoEstado = scanner.nextLine().toLowerCase();
            
            if (!nuevoEstado.matches("activo|inactivo")) {
                System.out.println("Estado no válido");
                return;
            }
            
            if (usuarioDAO.cambiarEstadoUsuario(usuario, nuevoEstado)) {
                System.out.println("Estado del usuario actualizado exitosamente");
            } else {
                System.out.println("Error al actualizar usuario. ¿El usuario existe?");
            }
        } catch (SQLException e) {
            System.out.println("Error al cambiar estado de usuario: " + e.getMessage());
        }
    }

    private void actualizarUsuario() {
        try {
            listarUsuarios();
            
            System.out.print("\nIngrese el nombre de usuario a modificar: ");
            String usuario = scanner.nextLine();
            
            Usuario usuarioActual = usuarioDAO.obtenerUsuarioPorId(usuario);
            
            if (usuarioActual == null) {
                System.out.println("Usuario no encontrado");
                return;
            }
            
            System.out.println("\nDeje en blanco los campos que no desea cambiar");
            System.out.printf("Contraseña actual: %s. Nueva contraseña: ", usuarioActual.getContrasena());
            String contrasena = scanner.nextLine();
            System.out.printf("Nombre actual: %s. Nuevo nombre: ", usuarioActual.getNombreCompleto());
            String nombreCompleto = scanner.nextLine();
            System.out.printf("Tipo actual: %s. Nuevo tipo: ", usuarioActual.getTipoUsuario());
            String tipo = scanner.nextLine();
            System.out.printf("Estado actual: %s. Nuevo estado: ", usuarioActual.getEstado());
            String estado = scanner.nextLine();
            
            if (!contrasena.isEmpty()) usuarioActual.setContrasena(contrasena);
            if (!nombreCompleto.isEmpty()) usuarioActual.setNombreCompleto(nombreCompleto);
            if (!tipo.isEmpty()) usuarioActual.setTipoUsuario(tipo);
            if (!estado.isEmpty()) usuarioActual.setEstado(estado);
            
            if (usuarioDAO.actualizarUsuario(usuarioActual)) {
                System.out.println("Usuario actualizado exitosamente");
            } else {
                System.out.println("Error al actualizar usuario");
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar usuario: " + e.getMessage());
        }
    }

    public void menuCobrarNotasPago() {
        try {
            List<NotaPago> notasPendientes = notaPagoDAO.obtenerNotasPagoPendientes();
            
            if (notasPendientes.isEmpty()) {
                System.out.println("\nNo hay notas de pago pendientes");
                return;
            }

            System.out.println("\n=== NOTAS DE PAGO PENDIENTES ===");
            for (int i = 0; i < notasPendientes.size(); i++) {
                NotaPago nota = notasPendientes.get(i);
                System.out.printf("%d. Nota #%d | Mozo: %s | Total: S/%.2f%n",
                        i + 1, nota.getIdNota(), nota.getUsuarioMozo(), nota.getMontoTotal());
            }

            System.out.print("\nSeleccione una nota para cobrar (0 para cancelar): ");
            int seleccion = scanner.nextInt();
            scanner.nextLine();

            if (seleccion > 0 && seleccion <= notasPendientes.size()) {
                NotaPago nota = notasPendientes.get(seleccion - 1);
                if (notaPagoDAO.actualizarEstadoNota(nota.getIdNota(), NotaPagoDAO.ESTADO_PAGADO)) {
                    System.out.println("Nota de pago marcada como pagada");
                } else {
                    System.out.println("Error al actualizar la nota de pago");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al procesar notas de pago: " + e.getMessage());
        }
    }

    public void cerrarCaja() {
        System.out.println("\n=== CERRAR CAJA ===");
        System.out.println("¿Está seguro que desea cerrar la caja? (s/n)");
        String confirmacion = scanner.nextLine();
        
        if (confirmacion.equalsIgnoreCase("s")) {
            try {
                cierreDiaService.cerrarDia();
                System.out.println("Caja cerrada correctamente. Se han generado los reportes.");
            } catch (SQLException e) {
                System.out.println("Error al cerrar la caja: " + e.getMessage());
            }
        }
    }
}