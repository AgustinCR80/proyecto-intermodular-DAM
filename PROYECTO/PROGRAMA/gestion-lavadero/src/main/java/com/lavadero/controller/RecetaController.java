package com.lavadero.controller;

import com.lavadero.model.DetalleReceta;

import java.math.BigDecimal;
import java.util.List;


// Método que calcula el precio total de la receta
public class RecetaController {

    public BigDecimal calcularCosteTotal(List<DetalleReceta> detalles) {

        // Inicializamos a cero el total
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleReceta dr : detalles) {
            total = total.add(dr.getCoste());
        // Iteramos la lista detalles de tipo DetalleReceta y ejecutamos el método getCoste()
        // a cada uno de los objetos detalleReceta, se van sumando los total obtenidos. La cantidad y precio
        // de cada objeto DetalleReceta se le fue asignada en la creación del objeto en el mapRow de DetalleRecetaDAO
        }
        return total;
    }
}//ENDCLASS
