package com.lavadero.model;

import com.lavadero.enums.EstadoGeneral;

public class Receta {

// Atributos
    private Integer id;                 // Integer (no int, por si es null antes de insertarlo)
    private String nombre;
    private String tipo;
    private String descripcion;
    private int tiempo;
    private EstadoGeneral estado;

// Constructor vacío (obligatorio para JDBC)
    public Receta() {}

// Constructor sin id (la base de datos lo genera automáticamente de forma incremental)
    public Receta(String nombre, String tipo, String descripcion, int tiempo, EstadoGeneral estado) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.tiempo = tiempo;
        this.estado = estado;
    }

// Constructor con id para el método UPDATE de ReceetaDao (no modifica estado)
    public Receta(Integer id, String nombre, String tipo, String descripcion, int tiempo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.tiempo = tiempo;
    }

// Métodos Getters y Setters
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}

    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre.trim().toUpperCase();}

    public String getTipo() {return tipo;}
    public void setTipo(String tipo) {this.tipo = tipo.trim().toUpperCase();}

    public String getDescripcion() {return descripcion;}
    public void setDescripcion(String descripcion) {this.descripcion = descripcion.trim();}

    public int getTiempo() {return tiempo;}
    public void setTiempo(int tiempo) {this.tiempo = tiempo;}

    public EstadoGeneral getEstado() {return estado;}
    public void setEstado(EstadoGeneral estado) {this.estado = estado;}

    public String getInfo(){
        return  "id: " + id +
                ", nombre: " + nombre +
                ", tipo: " + tipo +
                ", descripción: " + descripcion +
                ", tiempo: " + tiempo +
                ", estado: " + estado
                ;
    }

// Método toString
    @Override
    public String toString() {
        return nombre;
    }
}//ENDCLASS