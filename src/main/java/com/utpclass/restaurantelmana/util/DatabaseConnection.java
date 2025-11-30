package com.utpclass.restaurantelmana.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    
    private static final String URL = "jdbc:postgresql://localhost:5432/restaurante";
    private static final String USER = "Y_Nayra";
    private static final String PASSWORD = "";

    private DatabaseConnection() throws SQLException {
        try {
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Error al crear conexión a la BD: " + e.getMessage());
            throw e;
        }
    }

    public static Connection getConnection() throws SQLException {
        if (instance == null) {
            instance = new DatabaseConnection();
        } else if (instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance.connection;
    }

    public static void close() {
        try {
            if (instance != null && !instance.connection.isClosed()) {
                instance.connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}
