package com.utpclass.restaurantelmana.service;

import com.utpclass.restaurantelmana.DAO.ProductoDAO;
import com.utpclass.restaurantelmana.model.Producto;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

public class ProductoService {
    private final ProductoDAO productoDAO = new ProductoDAO();

    /**
     * Actualiza el stock y disponibilidad de un producto
     * @param idProducto ID del producto a actualizar
     * @param nuevoStock Nuevo valor de stock
     * @return true si la actualización fue exitosa, false en caso contrario
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public boolean actualizarStockProducto(int idProducto, int nuevoStock) throws SQLException {
        Producto producto = productoDAO.obtenerProductoPorId(idProducto);
        if (producto == null) {
            return false;
        }

        producto.setStock(nuevoStock);
        producto.setDisponible(nuevoStock > 0);
        return productoDAO.actualizarProducto(producto);
    }

    /**
     * Obtiene productos disponibles filtrados por tipo
     * @param tipo Tipo de producto a filtrar (entrada, plato_principal, etc.)
     * @return Lista de productos disponibles del tipo especificado
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<Producto> obtenerProductosDisponiblesPorTipo(String tipo) throws SQLException {
        return productoDAO.obtenerProductosDisponiblesPorTipo(tipo);
    }

    /**
     * Obtiene productos según el horario del día
     * @return Lista de productos prioritarios para el horario actual
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<Producto> obtenerProductosPorHorario() throws SQLException {
        int horaActual = LocalTime.now().getHour();
        String tipoPrioritario = (horaActual >= 6 && horaActual < 11) ? "desayuno" : 
                               (horaActual >= 11 && horaActual < 15) ? "almuerzo" : 
                               "cena";
        return productoDAO.obtenerProductosDisponiblesPorTipo(tipoPrioritario);
    }

    /**
     * Obtiene todos los productos disponibles
     * @return Lista de todos los productos disponibles
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public List<Producto> obtenerTodosProductosDisponibles() throws SQLException {
        return productoDAO.obtenerProductosDisponibles();
    }

    /**
     * Obtiene un producto por su ID
     * @param idProducto ID del producto a buscar
     * @return Producto encontrado o null si no existe
     * @throws SQLException Si ocurre un error al acceder a la base de datos
     */
    public Producto obtenerProductoPorId(int idProducto) throws SQLException {
        return productoDAO.obtenerProductoPorId(idProducto);
    }
}