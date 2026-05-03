package com.lavadero.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Lavado {

// Atributos
    private Integer id;                  // Integer (no int, por si es null antes de insertarlo)
    private Integer cisternaId;
    private Integer recetaId;
    private Integer usuarioId;
    private LocalDateTime fechaInicio;   // LocalDateTime (porque en BD es TIMESTAMP)
    private BigDecimal precio;
    private String observaciones;

// Atributos extra para mostrar en JavaFX
    private String cisternaMatricula;
    private String clienteNombre;
    private Integer clienteId;
    private String recetaNombre;
    private String usuarioNombre;

// Constructor vacío (JDBC) (obligatorio para JDBC)
    public Lavado(){}

// Constructor sin id (la base de datos lo genera automáticamente de forma incremental)
// No se añade la fechaAlta porque Postgres lo hace automáticamente al crear el registro
    public Lavado(Integer cisternaId, Integer recetaId, Integer usuarioId, BigDecimal precio, String observaciones) {
        this.cisternaId = cisternaId;
        this.recetaId = recetaId;
        this.usuarioId = usuarioId;
        this.precio = precio;
        this.observaciones = observaciones;
    }

// Métodos Getters y Setters
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}

    public Integer getCisternaId() {return cisternaId;}
    public void setCisternaId(Integer cisternaId) {this.cisternaId = cisternaId;}

    public Integer getRecetaId() {return recetaId;}
    public void setRecetaId(Integer recetaId) {this.recetaId = recetaId;}

    public Integer getUsuarioId() {return usuarioId;}
    public void setUsuarioId(Integer usuarioId) {this.usuarioId = usuarioId;}

    public LocalDateTime getFechaInicio() {return fechaInicio;}
    public void setFechaInicio(LocalDateTime fechaInicio) {this.fechaInicio = fechaInicio;}

    public BigDecimal getPrecio() {return precio;}
    public void setPrecio(BigDecimal precio) {this.precio = precio;}

    public String getObservaciones() {return observaciones;}
    public void setObservaciones(String observaciones) {this.observaciones = observaciones;}

    public String getCisternaMatricula() {return cisternaMatricula;}
    public void setCisternaMatricula(String cisternaMatricula) {this.cisternaMatricula = cisternaMatricula;}

    public String getRecetaNombre() {return recetaNombre;}
    public void setRecetaNombre(String recetaNombre) {this.recetaNombre = recetaNombre;}

    public String getUsuarioNombre() {return usuarioNombre;}
    public void setUsuarioNombre(String usuarioNombre) {this.usuarioNombre = usuarioNombre;}

    public String getClienteNombre() {return clienteNombre;}
    public void setClienteNombre(String clienteNombre) {this.clienteNombre = clienteNombre;}

    public Integer getClienteId() {return clienteId;}
    public void setClienteId(Integer clienteId) {this.clienteId = clienteId;}

    public String getInfo(){

        // Formatear fecha DataTime
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return  "id: " + id +
                ", cisterna: " + cisternaMatricula +
                ", cliente: " + clienteNombre +
                ", receta: " + recetaNombre +
                ", precio: " + precio +
                " €" +
                ", fecha lavado: " +
                (fechaInicio != null ? fechaInicio.format(formatter) : "") +
                ", usuario: " + usuarioNombre
                ;
    }

// Método toString
    @Override
    public String toString() {
        return "Lavado{" +
                "id=" + id +
                ", cisterna=" + cisternaMatricula +
                ", cliente=" + clienteNombre +
                ", receta=" + recetaNombre +
                ", usuario=" + usuarioNombre +
                ", fechaInicio=" + fechaInicio +
                ", precio=" + precio +
                ", observaciones=" + observaciones + '\'' +
                '}';
    }
}//ENDCLASS

