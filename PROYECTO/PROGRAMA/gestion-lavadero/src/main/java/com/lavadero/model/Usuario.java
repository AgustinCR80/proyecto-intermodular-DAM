package com.lavadero.model;

import com.lavadero.enums.EstadoGeneral;
import com.lavadero.enums.Rol;

public class Usuario {

// Atributos
    private Integer id;             // Integer (no int, por si es null antes de insertarlo)
    private String username;
    private String password;
    private Rol rol;
    private EstadoGeneral estado;

// Constructor vacío (obligatorio para JDBC)
    public Usuario(){}

// Constructor sin id (la base de datos lo genera automáticamente de forma incremental)
    public Usuario(String username, String password, Rol rol, EstadoGeneral estado) {
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.estado = estado;
    }

// Constructor con id usado para método UPDATE de UsuarioDAO (no modifica estado)
    public Usuario(int id, String username, String password, Rol rol) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

// Métodos Getters y Setters
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}

    public String getUsername() {return username;}
    public void setUsername(String username) {this.username = username;}

    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}

    public Rol getRol() {return rol;}
    public void setRol(Rol rol) {this.rol = rol;}

    public EstadoGeneral getEstado() {return estado;}
    public void setEstado(EstadoGeneral estado) {this.estado = estado;}

    public String getInfo() {
        return  "id: " + id +
                ", username: " + username +
                ", rol: " + rol +
                ", estado: " + estado
                ;
    }

    @Override
    public String toString() {
        return username;
    }
}//ENDCLASS

