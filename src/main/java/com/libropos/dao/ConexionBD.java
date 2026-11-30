package com.libropos.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/libropos?useSSL=false&serverTimezone=America/Merida&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    public static void main(String[] args) {
        try (Connection conn = obtenerConexion()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Conexion exitosa a la base de datos libropos.");
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar con MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}