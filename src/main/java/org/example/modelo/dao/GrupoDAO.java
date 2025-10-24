package org.example.modelo.dao;

import org.example.modelo.Conexion;
import org.example.modelo.Grupo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO: Data Access Object para la entidad Grupo
// Proporciona métodos CRUD para interactuar con la base de datos y eliminacion cascada

public class GrupoDAO {

    private final Conexion conexionDB;
    // CRÍTICO: Dependencia para garantizar la integridad referencial

    private ContactoDAO contactoDAO;

    public GrupoDAO() {
        this.conexionDB = new Conexion();
    }

    // ==========================================================
    // METODO DE INYECCIÓN DE DEPENDENCIA (Necesario para la eliminación en cascada)
    // ==========================================================
    public void setContactoDAO(ContactoDAO contactoDAO) {
        this.contactoDAO = contactoDAO;
    }



    // C - CREATE (Guardar/Insertar un nuevo grupo)


    public boolean guardar(Grupo grupo) {
        // La tabla Grupos tiene: id_grupo, nombre, id_usuario
        String SQL_INSERT = "INSERT INTO Grupos (nombre, id_usuario) VALUES (?, ?)";

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, grupo.getNombreGrupo());
            ps.setInt(2, grupo.getIdUsuario());

            int filasAfectadas = ps.executeUpdate();

            // Opcional: obtener el ID generado y actualizar el objeto Grupo
            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        grupo.setIdGrupo(rs.getInt(1));
                    }
                }
            }
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al guardar grupo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================================
    // R - READ (Obtener todos los grupos del usuario)
    // ==========================================================
    public List<Grupo> obtenerTodos(int idUsuario) {
        String SQL_SELECT = "SELECT id_grupo, nombre, id_usuario FROM Grupos WHERE id_usuario = ? ORDER BY nombre";
        List<Grupo> listaGrupos = new ArrayList<>();

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grupo grupo = new Grupo(
                            rs.getInt("id_grupo"),
                            rs.getString("nombre"),
                            rs.getInt("id_usuario")
                    );
                    listaGrupos.add(grupo);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener grupos: " + e.getMessage());
            e.printStackTrace();
        }
        return listaGrupos;
    }

    // ==========================================================
    // R - READ (Obtener grupo por ID y por Usuario)
    // ==========================================================
    public Grupo obtenerPorId(int idGrupo, int idUsuario) {
        String SQL_SELECT_BY_ID = "SELECT id_grupo, nombre, id_usuario FROM Grupos WHERE id_grupo = ? AND id_usuario = ?";
        Grupo grupo = null;

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setInt(1, idGrupo);
            ps.setInt(2, idUsuario); // Filtro de seguridad

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    grupo = new Grupo(
                            rs.getInt("id_grupo"),
                            rs.getString("nombre"),
                            rs.getInt("id_usuario")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener grupo por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return grupo;
    }

    // ==========================================================
    // R - READ (Obtener grupo por Nombre)
    // ==========================================================
    public Grupo obtenerPorNombre(String nombre, int idUsuario) {
        String SQL_SELECT_BY_NAME = "SELECT id_grupo, nombre, id_usuario FROM Grupos WHERE nombre = ? AND id_usuario = ?";
        Grupo grupo = null;

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_NAME)) {

            ps.setString(1, nombre);
            ps.setInt(2, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    grupo = new Grupo(
                            rs.getInt("id_grupo"),
                            rs.getString("nombre"),
                            rs.getInt("id_usuario")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener grupo por Nombre: " + e.getMessage());
            e.printStackTrace();
        }
        return grupo;
    }


    // ==========================================================
    // U - UPDATE (Actualizar un grupo) - Exclusivo por usuario
    // ==========================================================
    public boolean actualizar(Grupo grupo) {
        String SQL_UPDATE = "UPDATE Grupos SET nombre = ? WHERE id_grupo = ? AND id_usuario = ?";

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, grupo.getNombreGrupo());
            ps.setInt(2, grupo.getIdGrupo());
            ps.setInt(3, grupo.getIdUsuario()); // Filtro de seguridad

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar grupo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================================
    // D - DELETE (Eliminar un grupo) - Exclusivo por usuario
    // Implementación con TRANSACCIÓN para eliminar contactos en cascada.
    // ==========================================================
    public boolean eliminar(int idGrupo, int idUsuario) {
        if (contactoDAO == null) {
            System.err.println("Error: ContactoDAO no ha sido inyectado en GrupoDAO. No se puede garantizar la eliminación en cascada.");
            return false;
        }

        String SQL_DELETE_GRUPO = "DELETE FROM Grupos WHERE id_grupo = ? AND id_usuario = ?";
        Connection conn = null;

        try {
            conn = conexionDB.getConexion();
            conn.setAutoCommit(false); // 1. Iniciar Transacción

            // Paso 2: CRÍTICO: Eliminar todos los contactos asociados al grupo.

            if (!contactoDAO.eliminarContactosPorIdGrupo(idGrupo, idUsuario)) {
                // Si ContactoDAO falla, hacemos rollback.
                System.err.println("Error: Falló la eliminación de contactos asociados al grupo.");
                conn.rollback();
                return false;
            }

            // Paso 3: Eliminar el grupo
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_GRUPO)) {
                ps.setInt(1, idGrupo);
                ps.setInt(2, idUsuario);

                int filasAfectadas = ps.executeUpdate();

                if (filasAfectadas > 0) {
                    conn.commit(); // 4. Confirmar la transacción
                    return true;
                } else {
                    conn.rollback(); // El grupo no existe o no pertenece al usuario, deshacer
                    return false;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en transacción de eliminación de grupo y contactos: " + e.getMessage());
            // En caso de excepción, intentamos deshacer
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error durante rollback: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            // 5. Restaurar auto-commit y cerrar conexión
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al restaurar auto-commit o cerrar conexión: " + e.getMessage());
                }
            }
        }
    }
}
