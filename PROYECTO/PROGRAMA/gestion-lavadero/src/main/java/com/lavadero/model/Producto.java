package com.lavadero.model;

import com.lavadero.enums.EstadoGeneral;

import java.math.BigDecimal;

public class Producto {

// Atributos
    private Integer id;                 // Integer (no int, por si es null antes de insertarlo)
    private String nombre;
    private BigDecimal precio;
    private String descripcion;
    private EstadoGeneral estado;

// Constructor vacío (obligatorio para JDBC)
    public Producto() {}

// Constructor sin id (la base de datos lo genera automáticamente de forma incremental) ni Estado
    public Producto(String nombre, BigDecimal precio, String descripcion) {
        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
    }

// Constructor con id para el método UPDATE de ProductoDao (no modifica estado ni fechaAlta)
    public Producto(Integer id, String nombre, BigDecimal precio, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
    }

// Métodos Getters y Setters
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}

    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre.trim().toUpperCase();}

    public BigDecimal getPrecio() {return precio;}
    public void setPrecio(BigDecimal precio) {this.precio = precio;}

    public String getDescripcion() {return descripcion;}
    public void setDescripcion(String descripcion) {this.descripcion = descripcion.trim().toUpperCase();}

    public EstadoGeneral getEstado() {return estado;}
    public void setEstado(EstadoGeneral estado) {this.estado = estado;}

    public String getInfo(){
        return  "id: " + id +
                ", nombre: " + nombre +
                ", precio: " + precio +
                ", estado: " + estado
                ;
    }

// Método toString
    @Override
    public String toString() {
        return nombre;
    }
}//ENDCLASS