package com.controlasistencia.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL =
        System.getenv("DB_URL");

    private static final String USER =
        System.getenv("DB_USER");

    private static final String PASSWORD =
        System.getenv("DB_PASSWORD");

    public static Connection conectar() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
            );

        } catch (ClassNotFoundException e) {

            throw new RuntimeException(
                "No se encontró el Driver MySQL",
                e
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                "Error al conectar con la base de datos",
                e
            );
        }
    }
}