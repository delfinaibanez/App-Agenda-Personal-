package org.example.modelo;
// bibliotecas //

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    public Connection getConexion() {
        String url = "jdbc:mysql://localhost:3306/aplicacion_agenda_db";
        String usuario = "root";
        String contrasena = "";

        try {
            return DriverManager.getConnection(url, usuario, contrasena);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}