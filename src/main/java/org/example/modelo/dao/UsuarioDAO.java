package org.example.modelo.dao;

import org.example.modelo.Conexion;
import org.example.modelo.Usuario;
import java.sql.*;

// DAO (Data Access Object) para la entidad Usuario

public class UsuarioDAO {

    private final Conexion conexionDB;

    public UsuarioDAO() {
        this.conexionDB = new Conexion();
    }

    // ==========================================================
    // C - CREATE (nuevo usuario)
    // ==========================================================
    public boolean insertarUsuario(Usuario usuario) {
        String SQL_INSERT = "INSERT INTO Usuarios (nombre_usuario, contrasena) VALUES (?, ?)";

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setString(1, usuario.getNombreUsuario());
            ps.setString(2, usuario.getContrasena());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear usuario: " + e.getMessage());
            // Esto devolverá 'false' si el nombre de usuario ya existe (debido al UNIQUE)
            return false;
        }
    }

    // ==========================================================
    // R - READ (Validar Usuario para Login)
    // ==========================================================

    public Usuario validarUsuario(String nombreUsuario, String contrasena) {
        // La consulta SQL usa la columna 'contrasena'
        String SQL_SELECT = "SELECT id_usuario, nombre_usuario, contrasena FROM Usuarios WHERE nombre_usuario = ? AND contrasena = ?";

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT)) {

            ps.setString(1, nombreUsuario);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Autenticación exitosa: se retorna el objeto Usuario completo
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre_usuario"),
                            rs.getString("contrasena") // Aunque no es necesario, es buena práctica devolverlo
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de base de datos al validar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return null; // Autenticación fallida
    }
}