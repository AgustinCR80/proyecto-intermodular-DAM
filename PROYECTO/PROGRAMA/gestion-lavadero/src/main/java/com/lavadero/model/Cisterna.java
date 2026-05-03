package com.lavadero.model;

import com.lavadero.enums.EstadoGeneral;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Cisterna {

// Atributos
    private Integer id;                     // Integer (no int, por si es null antes de insertarlo)
    private String matricula;
    private double capacidadLitros;
    private String material;
    private LocalDateTime fechaAlta;        // LocalDateTime (porque en BD es TIMESTAMP)
    private EstadoGeneral estado;
    private Integer clienteId;
    private String clienteNombre;           // Al listar las cisternas podemos saber además del clienteId el nombre del cliente

// Constructor vacío (obligatorio para JDBC)
    public Cisterna() {}

// Constructor sin id (la base de datos lo genera automáticamente de forma incremental) y Estado.
// No se añade la fechaAlta porque Postgres lo hace automáticamente al crear el registro
    public Cisterna(String matricula, double capacidadLitros, String material, Integer clienteId) {
        this.matricula = matricula;
        this.capacidadLitros = capacidadLitros;
        this.material = material;
        this.clienteId = clienteId;
    }

    // Constructor con id usado para método UPDATE de CisternaDAO (no modifica estado ni fechaAlta)
    public Cisterna(Integer id, String matricula, double capacidadLitros, String material, Integer clienteId) {
        this.id = id;
        this.matricula = matricula;
        this.capacidadLitros = capacidadLitros;
        this.material = material;
        this.clienteId = clienteId;
    }

// Métodos Getters y Setters
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}

    public String getMatricula() {return matricula;}
    public void setMatricula(String matricula) {this.matricula = matricula.trim().toUpperCase();}

    public double getCapacidadLitros() {return capacidadLitros;}
    public void setCapacidadLitros(double capacidadLitros) {this.capacidadLitros = capacidadLitros;}

    public String getMaterial() {return material;}
    public void setMaterial(String material) {this.material = material.trim().toUpperCase();}

    public LocalDateTime getFechaAlta() {return fechaAlta;}
    public void setFechaAlta(LocalDateTime fechaAlta) {this.fechaAlta = fechaAlta;}

    public EstadoGeneral getEstado() {return estado;}
    public void setEstado(EstadoGeneral estado) {this.estado = estado;}

    public Integer getClienteId() {return clienteId;}
    public void setClienteId(Integer clienteId) {this.clienteId = clienteId;}

    public String getClienteNombre() {return clienteNombre;}
    public void setClienteNombre(String clienteNombre) {this.clienteNombre = clienteNombre;}

    public String getinfo() {

        // Formatear fecha DataTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return  "id:" + id +
                ", matricula: " + matricula +
                ", capacidad litros: " + capacidadLitros +
                ", material: " + material +
                ", fecha alta: " +
                (fechaAlta != null ? fechaAlta.format(formatter) : "") +
                ", estado: " + estado +
                ", nombre cliente: " + clienteNombre
                ;
    }

// Método toString()
    @Override
    public String toString() {
        return matricula;
    }
}//ENDCLASS