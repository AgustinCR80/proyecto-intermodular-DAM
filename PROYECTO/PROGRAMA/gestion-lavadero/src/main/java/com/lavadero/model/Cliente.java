package com.lavadero.model;

import com.lavadero.enums.EstadoGeneral;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Cliente {

// Atributos
    private Integer id;                // Integer (no int, por si es null antes de insertarlo)
    private String nombre;
    private String dniCif;
    private String email;
    private String telefono;
    private String direccion;
    private LocalDateTime fechaAlta;   // LocalDateTime (porque en BD es TIMESTAMP)
    private EstadoGeneral estado;

// Constructor vacío (obligatorio para JDBC)
    public Cliente() {}

// Constructor sin id (la base de datos lo genera automáticamente de forma incremental) y Estado.
// No se añade la fechaAlta porque Postgres lo hace automáticamente al crear el registro
    public Cliente(String nombre, String dniCif, String email,
                   String telefono, String direccion) {
        this.nombre = nombre;
        this.dniCif = dniCif;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
    }

// Constructor con id usado para método UPDATE de ClienteaDAO (no modifica estado ni fechaAlta)
    public Cliente(Integer id, String nombre, String dniCif, String email,
                   String telefono, String direccion) {
        this.id = id;
        this.nombre = nombre;
        this.dniCif = dniCif;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
    }

// Métodos Getters y Setters
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}

    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre.trim().toUpperCase();}

    public String getDniCif() {return dniCif;}
    public void setDniCif(String dniCif) {this.dniCif = dniCif.trim().toUpperCase();}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email.trim().toLowerCase();}

    public String getTelefono() {return telefono;}
    public void setTelefono(String telefono) {this.telefono = telefono.trim();}

    public String getDireccion() {return direccion;}
    public void setDireccion(String direccion) {this.direccion = direccion.trim().toUpperCase();}

    public LocalDateTime getFechaAlta() {return fechaAlta;}
    public void setFechaAlta(LocalDateTime fechaAlta) {this.fechaAlta = fechaAlta;}

    public EstadoGeneral getEstado() {return estado;}
    public void setEstado(EstadoGeneral estado) {this.estado = estado;}

    public String getInfo(){

        // Formatear fecha DataTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return  "id: " + id +
                ", nombre: " + nombre +
                ", dniCif: " + dniCif +
                ", email: " + email +
                ", teléfono: " + telefono +
                ", dirección: " + direccion +
                ", fecha alta: " +
                (fechaAlta != null ? fechaAlta.format(formatter) : "") +
                ", estado: " + estado
                ;
    }

// Método toString
    @Override
    public String toString() {
        return nombre;
    }
}//ENDCLASS
