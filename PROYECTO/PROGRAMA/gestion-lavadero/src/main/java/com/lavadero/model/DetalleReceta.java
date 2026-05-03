package com.lavadero.model;

import java.math.BigDecimal;

public class DetalleReceta {

// Atributos
    private Integer recetaId;           // Integer (no int, por si es null antes de insertarlo)
    private Integer productoId;         // Integer (no int, por si es null antes de insertarlo)
    private BigDecimal cantidad;
    private String recetaNombre;      // Campo extra útil para JavaFX (JOIN)
    private String productoNombre;      // Campo extra útil para JavaFX (JOIN)
    private BigDecimal precioProducto;  // Campo extra útil para JavaFX (JOIN)

// Constructor vacío (obligatorio para JDBC)
    public DetalleReceta() {}

// Constructor
    public DetalleReceta(Integer recetaId, Integer productoId, BigDecimal cantidad) {
        this.recetaId = recetaId;
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

// Método para calcular el coste total del producto en la receta
public BigDecimal getCoste() {
    if (precioProducto == null || cantidad == null) {
        return BigDecimal.ZERO;
    }
    return precioProducto.multiply(cantidad);  // El precioProducto y la cantidad se obtienen del
}                                              // objeto DetalleReceta creado en el mapRow de DetalleRecetaDAO

// Métodos Getters y Setters
    public Integer getRecetaId() {return recetaId;}
    public void setRecetaId(Integer recetaId) { this.recetaId = recetaId;}

    public Integer getProductoId() {return productoId;}
    public void setProductoId(Integer productoId) {this.productoId = productoId;}

    public BigDecimal getCantidad() {return cantidad;}
    public void setCantidad(BigDecimal cantidad) {this.cantidad = cantidad;}

    public String getRecetaNombre() {return recetaNombre;}
    public void setRecetaNombre(String recetaNombre) {this.recetaNombre = recetaNombre;}

    public String getProductoNombre() {return productoNombre;}
    public void setProductoNombre(String productoNombre) {this.productoNombre = productoNombre;}

    public BigDecimal getPrecioProducto() {return precioProducto;}
    public void setPrecioProducto(BigDecimal precioProducto) {this.precioProducto = precioProducto;}

// Método toString
    @Override
    public String toString() {
        return "DetalleReceta{" +
                "recetaId=" + recetaId +
                ", productoId=" + productoId +
                ", recetaNombre='" + recetaNombre + '\'' +
                ", productoNombre='" + productoNombre + '\'' +
                ", cantidad=" + cantidad +
                ", precio=" + precioProducto +
                '}';
    }
}//ENDCLASS
