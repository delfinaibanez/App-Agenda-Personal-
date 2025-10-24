package org.example.modelo.dao;

import org.example.modelo.Conexion;
import org.example.modelo.Contacto;
import org.example.modelo.Grupo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de Acceso a Datos para Contactos, utilizando JDBC.
 * Sincronizada con la estructura de la tabla Contactos (sin campo 'apellido').
 * Depende de GrupoDAO para obtener el objeto Grupo completo.
 */
public class ContactoDAO {

    private final Conexion conexionDB;
    // CRÍTICO: Esta dependencia se establecerá mediante un setter (Inyección de Dependencia)
    private GrupoDAO grupoDAO;

    // Consultas SQL
    private static final String SQL_INSERT =
            "INSERT INTO Contactos (nombre, telefono, email, id_grupo, id_usuario) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE Contactos SET nombre = ?, telefono = ?, email = ?, id_grupo = ? WHERE id_contacto = ? AND id_usuario = ?";
    private static final String SQL_DELETE =
            "DELETE FROM Contactos WHERE id_contacto = ? AND id_usuario = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id_contacto, nombre, telefono, email, id_grupo, id_usuario FROM Contactos WHERE id_usuario = ? ORDER BY nombre";

    public ContactoDAO() {
        this.conexionDB = new Conexion();
    }

    // ==========================================================
    // MÉTODO DE INYECCIÓN DE DEPENDENCIA
    // Este método debe ser llamado inmediatamente después de crear ContactoDAO.
    // ==========================================================
    public void setGrupoDAO(GrupoDAO grupoDAO) {
        this.grupoDAO = grupoDAO;
    }


    // ==========================================================
    // C - CREATE (Guardar un nuevo contacto)
    // ==========================================================
    public boolean guardar(Contacto contacto) {
        try (Connection conn = conexionDB.getConexion();
             // Usamos RETURN_GENERATED_KEYS para obtener el ID recién creado si es necesario
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, contacto.getNombre());
            ps.setString(2, contacto.getTelefono());
            ps.setString(3, contacto.getEmail());

            // CRÍTICO: Usar setNull si el ID del grupo es nulo (contacto.getIdGrupo() es Integer)
            if (contacto.getIdGrupo() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, contacto.getIdGrupo());
            }

            ps.setInt(5, contacto.getIdUsuario());

            int filasAfectadas = ps.executeUpdate();

            // Opcional: obtener el ID generado y actualizar el objeto Contacto
            if (filasAfectadas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        contacto.setIdContacto(rs.getInt(1));
                    }
                }
            }
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.err.println("Error de Base de Datos al guardar contacto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================================
    // R - READ (Obtener todos los contactos) - FILTRADO POR USUARIO
    // ==========================================================
    public List<Contacto> obtenerTodos(int idUsuario) {
        List<Contacto> listaContactos = new ArrayList<>();
        // Aseguramos que grupoDAO fue inyectado
        if (grupoDAO == null) {
            System.err.println("Error: GrupoDAO no ha sido inyectado en ContactoDAO.");
            return listaContactos;
        }

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL)) {

            ps.setInt(1, idUsuario);

            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Usamos getObject() para leer un INT que puede ser NULL,
                    // y casteamos a Integer.
                    Integer idGrupoLeido = (Integer) rs.getObject("id_grupo");

                    Grupo grupoEncontrado = null;
                    if (idGrupoLeido != null && idGrupoLeido > 0) {
                        // CRÍTICO: Buscar el objeto Grupo pasando el idUsuario para asegurar la seguridad
                        grupoEncontrado = grupoDAO.obtenerPorId(idGrupoLeido, idUsuario);
                    }

                    Contacto contacto = new Contacto(
                            rs.getInt("id_contacto"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("email"),
                            grupoEncontrado, // Se pasa el objeto Grupo (o null)
                            rs.getInt("id_usuario")
                    );
                    listaContactos.add(contacto);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener contactos: " + e.getMessage());
            e.printStackTrace();
        }
        return listaContactos;
    }

    // ==========================================================
    // U - UPDATE (Actualizar un contacto existente) - FILTRADO POR USUARIO
    // ==========================================================
    public boolean actualizar(Contacto contacto) {
        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, contacto.getNombre());
            ps.setString(2, contacto.getTelefono());
            ps.setString(3, contacto.getEmail());

            // CRÍTICO: Usar setNull si el ID del grupo es nulo
            if (contacto.getIdGrupo() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, contacto.getIdGrupo());
            }

            ps.setInt(5, contacto.getIdContacto());
            ps.setInt(6, contacto.getIdUsuario()); // Filtro de seguridad

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar contacto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================================
    // D - DELETE (Eliminar un contacto) - FILTRADO POR USUARIO
    // ==========================================================
    public boolean eliminar(int idContacto, int idUsuario) {
        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idContacto);
            ps.setInt(2, idUsuario); // Filtro de seguridad

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar contacto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================================
    // CRÍTICO: Elimina todos los contactos de un grupo (Eliminación en cascada forzada).
    // Usado por GrupoDAO dentro de una transacción.
    // ==========================================================
    /**
     * Elimina todos los contactos que pertenecen al grupo especificado y al usuario dado.
     * Esta operación es llamada por GrupoDAO antes de eliminar el grupo.
     * @param idGrupo ID del grupo cuyos contactos serán eliminados.
     * @param idUsuario ID del usuario para el filtro de seguridad.
     * @return true si la operación se ejecuta (aunque no haya contactos afectados).
     */
    public boolean eliminarContactosPorIdGrupo(int idGrupo, int idUsuario) {
        // Consulta para eliminar contactos que pertenecen a ese grupo y usuario
        String SQL_DELETE_BY_GROUP = "DELETE FROM Contactos WHERE id_grupo = ? AND id_usuario = ?";

        // NOTA DE DISEÑO: Este método abre su propia conexión, lo que significa que no es estrictamente
        // parte de la transacción BEGIN/COMMIT de GrupoDAO. En caso de fallo en GrupoDAO (ej. rollback),
        // los contactos eliminados aquí seguirán eliminados. Se asume este riesgo por la simplicidad
        // de no pasar el objeto Connection entre DAOs.

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_BY_GROUP)) {

            ps.setInt(1, idGrupo);
            ps.setInt(2, idUsuario);

            // Devuelve true si la consulta se ejecuta ( >= 0 filas afectadas)
            return ps.executeUpdate() >= 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar contactos por id_grupo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    // ==========================================================
    // LÓGICA DE INTEGRIDAD: Limpia el grupo asignado a contactos
    // Esto previene errores de FK al eliminar el grupo.
    // ==========================================================
    /**
     * Establece el id_grupo a NULL en todos los contactos que pertenecen al grupo a eliminar.
     * @param idGrupo ID del grupo a limpiar.
     * @param idUsuario ID del usuario para el filtro de seguridad.
     * @return true si la operación se ejecuta (aunque no haya contactos afectados).
     */
    public boolean limpiarGrupoPorId(int idGrupo, int idUsuario) {
        // Consulta para poner id_grupo = NULL en todos los contactos de ese grupo
        String SQL_CLEANUP = "UPDATE Contactos SET id_grupo = NULL WHERE id_grupo = ? AND id_usuario = ?";

        try (Connection conn = conexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_CLEANUP)) {

            ps.setInt(1, idGrupo);
            ps.setInt(2, idUsuario);

            // Devuelve true si la consulta se ejecuta ( >= 0 filas afectadas)
            return ps.executeUpdate() >= 0;

        } catch (SQLException e) {
            System.err.println("Error al limpiar id_grupo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
