package org.example.modelo;


// Representa un contacto en la agenda, asociado a un usuario

public class Contacto {
    private int idContacto;
    private String nombre;
    private String telefono;
    private String email;
    private Grupo grupo;
    private int idUsuario;

    // Constructores

    public Contacto() { }


    public Contacto(int idContacto, String nombre, String telefono, String email, Grupo grupo, int idUsuario) {
        this.idContacto = idContacto;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.grupo = grupo;
        this.idUsuario = idUsuario;
    }

    // Constructor para creación
    public Contacto(String nombre, String telefono, String email, Grupo grupo, int idUsuario) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.grupo = grupo;
        this.idUsuario = idUsuario;
        this.idContacto = 0; // El ID se generará en la BD (AUTO_INCREMENT)
    }


    public int getIdContacto() { return idContacto; }
    public void setIdContacto(int idContacto) { this.idContacto = idContacto; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Grupo getGrupo() { return grupo; }
    public void setGrupo(Grupo grupo) { this.grupo = grupo; }

    //Retorna el ID del grupo asociado, o null si el contacto no tiene un grupo asignado.

    public Integer getIdGrupo() {
        if (grupo == null || grupo.getIdGrupo() == 0) {
            return null;
        }
        return grupo.getIdGrupo();
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    // override estetico //
    @Override
    public String toString() {
        // Se asume que getNombreGrupo() existe en la clase Grupo.
        String nombreGrupo = (grupo != null && grupo.getNombre() != null) ? grupo.getNombre() : "Sin Grupo";
        return "Contacto{" +
                "idContacto=" + idContacto +
                ", nombre='" + nombre + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", Grupo=" + nombreGrupo +
                ", idUsuario=" + idUsuario +
                '}';
    }
}