package org.example.modelo;

// Clase grupo de contactos

public class Grupo {
    private int idGrupo;
    private String nombreGrupo;
    private int idUsuario;

    // 1. CONSTRUCTOR
    public Grupo() {
    }

    public Grupo(int idGrupo, String nombreGrupo, int idUsuario) {
        this.idGrupo = idGrupo;
        this.nombreGrupo = nombreGrupo;
        this.idUsuario = idUsuario;
    }

    // Constructor para insertar  //
    public Grupo(String nombreGrupo, int idUsuario) {
        this.nombreGrupo = nombreGrupo;
        this.idUsuario = idUsuario;
    }

    // Constructor para listar  //
    public Grupo(int idGrupo, String nombreGrupo) {
        this.idGrupo = idGrupo;
        this.nombreGrupo = nombreGrupo;
    }

    // GETTER Y SETTER DE idGrupo
    public int getIdGrupo() { return idGrupo; }
    public void setIdGrupo(int idGrupo) { this.idGrupo = idGrupo; }


    public String getNombre() { return nombreGrupo; }

    public String getNombreGrupo() { return nombreGrupo; }
    public void setNombreGrupo(String nombreGrupo) { this.nombreGrupo = nombreGrupo; }

    // GETTER Y SETTER DE idUsuario

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }


    @Override
    public String toString() { return nombreGrupo; } // devuelve el nombre del grupo para el JComboBox //
}
