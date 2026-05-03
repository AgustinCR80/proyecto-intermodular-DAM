package com.lavadero.interfaces;

import java.util.List;

public interface ModuloTableController<T> {

    void cargarTabla(List<T> lista);

    void limpiarSeleccion();

    T getSeleccionado();

    List<T> getDatosTabla();

    void setFormController(Object formController);

}
