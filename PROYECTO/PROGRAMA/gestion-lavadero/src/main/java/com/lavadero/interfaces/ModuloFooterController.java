package com.lavadero.interfaces;

import com.lavadero.enums.Rol;

public interface ModuloFooterController {

    void mostrarMensaje(String mensaje);

    void limpiarMensaje();

    void setFormController(Object formController);

    void aplicarPermisos(Rol rol);
}
